package lifelink;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Saves and loads requests, blood stock and the activity log.
 * Multi-step changes run in one transaction so a failure leaves the data unchanged.
 */
public class DataDAO {

    // ---------- loading at start-up ----------

    /** Returns all requests (oldest first) or null if the database could not be read. */
    public Request[] loadRequests() {
        String sql = "SELECT requestId, customerId, requestType, bloodGroup, city, units, status FROM Requests ORDER BY requestId";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Request[] list = new Request[64];
            int n = 0;
            while (rs.next()) {
                if (n == list.length) {
                    Request[] bigger = new Request[list.length * 2];
                    for (int i = 0; i < n; i++) bigger[i] = list[i];
                    list = bigger;
                }
                list[n++] = new Request(rs.getInt(1), rs.getInt(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getInt(6), rs.getString(7));
            }
            Request[] exact = new Request[n];
            for (int i = 0; i < n; i++) exact[i] = list[i];
            return exact;
        } catch (SQLException e) {
            System.out.println("Could not load requests: " + e.getMessage());
            return null;
        }
    }

    public boolean loadInventory(Inventory inventory) {
        String sql = "SELECT bloodGroup, city, units FROM Inventory ORDER BY bloodGroup, city";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) inventory.addBlood(rs.getString(1), rs.getString(2), rs.getInt(3));
            return true;
        } catch (SQLException e) {
            System.out.println("Could not load inventory: " + e.getMessage());
            return false;
        }
    }

    /** Returns log lines oldest first ("2026-11-28 14:05 | message"), or null on error. */
    public String[] loadHistory() {
        String sql = "SELECT DATE_FORMAT(createdAt, '%Y-%m-%d %H:%i'), message FROM ActivityLog ORDER BY logId";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            String[] list = new String[64];
            int n = 0;
            while (rs.next()) {
                if (n == list.length) {
                    String[] bigger = new String[list.length * 2];
                    for (int i = 0; i < n; i++) bigger[i] = list[i];
                    list = bigger;
                }
                list[n++] = rs.getString(1) + " | " + rs.getString(2);
            }
            String[] exact = new String[n];
            for (int i = 0; i < n; i++) exact[i] = list[i];
            return exact;
        } catch (SQLException e) {
            System.out.println("Could not load activity history: " + e.getMessage());
            return null;
        }
    }

    // ---------- changes ----------

    /** Inserts a request and its log line. "{id}" in logMessage is replaced by the new ID. Returns the ID or -1. */
    public int insertRequest(int customerId, String type, String group, String city, int units, String logMessage) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Requests (customerId, requestType, bloodGroup, city, units, status) VALUES (?, ?, ?, ?, ?, 'PENDING')",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, customerId);
                ps.setString(2, type);
                ps.setString(3, group);
                ps.setString(4, city);
                ps.setInt(5, units);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) throw new SQLException("No request ID returned");
                    id = keys.getInt(1);
                }
            }
            log(con, logMessage.replace("{id}", String.valueOf(id)));
            con.commit();
            return id;
        } catch (SQLException e) {
            rollback(con);
            System.out.println("Could not save the request: " + e.getMessage());
            return -1;
        } finally {
            close(con);
        }
    }

    public boolean setStatus(int requestId, String status, String logMessage) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            updateStatus(con, requestId, status);
            log(con, logMessage);
            con.commit();
            return true;
        } catch (SQLException e) {
            rollback(con);
            System.out.println("Could not update the request: " + e.getMessage());
            return false;
        } finally {
            close(con);
        }
    }

    /** Marks a donation APPROVED and adds its units to stock in one transaction. */
    public boolean approveDonation(int requestId, String group, String city, int units, String logMessage) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Inventory (bloodGroup, city, units) VALUES (?, ?, ?) "
                  + "ON DUPLICATE KEY UPDATE units = units + VALUES(units)")) {
                ps.setString(1, group);
                ps.setString(2, city);
                ps.setInt(3, units);
                ps.executeUpdate();
            }
            updateStatus(con, requestId, "APPROVED");
            log(con, logMessage);
            con.commit();
            return true;
        } catch (SQLException e) {
            rollback(con);
            System.out.println("Could not approve the donation: " + e.getMessage());
            return false;
        } finally {
            close(con);
        }
    }

    /** Takes units out of stock and marks the request FULFILLED. Returns 1 = done, 0 = not enough stock, -1 = error. */
    public int fulfillRequest(int requestId, String group, String city, int units, String logMessage) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);
            int changed;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE Inventory SET units = units - ? WHERE bloodGroup = ? AND city = ? AND units >= ?")) {
                ps.setInt(1, units);
                ps.setString(2, group);
                ps.setString(3, city);
                ps.setInt(4, units);
                changed = ps.executeUpdate();
            }
            if (changed == 0) {
                rollback(con);
                return 0;
            }
            updateStatus(con, requestId, "FULFILLED");
            log(con, logMessage);
            con.commit();
            return 1;
        } catch (SQLException e) {
            rollback(con);
            System.out.println("Could not complete the request: " + e.getMessage());
            return -1;
        } finally {
            close(con);
        }
    }

    // ---------- helpers ----------

    private void updateStatus(Connection con, int requestId, String status) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("UPDATE Requests SET status = ? WHERE requestId = ?")) {
            ps.setString(1, status);
            ps.setInt(2, requestId);
            if (ps.executeUpdate() != 1) throw new SQLException("Request #" + requestId + " not found");
        }
    }

    private void log(Connection con, String message) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement("INSERT INTO ActivityLog (message) VALUES (?)")) {
            ps.setString(1, message.length() > 255 ? message.substring(0, 255) : message);
            ps.executeUpdate();
        }
    }

    private void rollback(Connection con) {
        if (con != null) {
            try { con.rollback(); } catch (SQLException ignored) { }
        }
    }

    private void close(Connection con) {
        if (con != null) {
            try { con.close(); } catch (SQLException ignored) { }
        }
    }
}
