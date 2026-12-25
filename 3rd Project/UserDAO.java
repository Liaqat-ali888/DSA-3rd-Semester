package lifelink;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean usernameExists(String username, boolean admin) {
        String table = admin ? "Admins" : "Customers";
        String column = admin ? "adminUsername" : "custUsername";
        String sql = "SELECT 1 FROM " + table + " WHERE " + column + " = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return true;
        }
    }

    public boolean registerAdmin(String name, String username, String password) {
        String sql = "INSERT INTO Admins (adminName, adminUsername, adminPassword) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, PasswordUtil.hash(password));
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Admin registration database error: " + e.getMessage());
            return false;
        }
    }

    public boolean registerCustomer(String name, String city, int age,
                                    String username, String password) {
        String sql = "INSERT INTO Customers (custName, custCity, custAge, custUsername, custPassword) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, city);
            ps.setInt(3, age);
            ps.setString(4, username);
            ps.setString(5, PasswordUtil.hash(password));
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Customer registration database error: " + e.getMessage());
            return false;
        }
    }

    public Admin loginAdmin(String username, String password) {
        String sql = "SELECT adminId, adminName, adminUsername, adminPassword FROM Admins WHERE adminUsername = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("adminPassword"))) {
                    return new Admin(rs.getInt("adminId"), rs.getString("adminName"),
                            rs.getString("adminUsername"), "");
                }
            }
        } catch (SQLException e) {
            System.out.println("Admin login database error: " + e.getMessage());
        }
        return null;
    }

    public Customer loginCustomer(String username, String password) {
        String sql = "SELECT custId, custName, custCity, custAge, custUsername, custPassword FROM Customers WHERE custUsername = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("custPassword"))) {
                    return new Customer(rs.getInt("custId"), rs.getString("custName"),
                            rs.getString("custUsername"), "",
                            rs.getString("custCity"), rs.getInt("custAge"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Customer login database error: " + e.getMessage());
        }
        return null;
    }
}
