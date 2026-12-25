package lifelink;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates all tables when they do not exist yet. */
public class Schema {
    private static final String[] TABLES = {
        "CREATE TABLE IF NOT EXISTS Admins ("
      + " adminId INT AUTO_INCREMENT PRIMARY KEY,"
      + " adminName VARCHAR(100) NOT NULL,"
      + " adminUsername VARCHAR(60) NOT NULL UNIQUE,"
      + " adminPassword VARCHAR(255) NOT NULL)",

        "CREATE TABLE IF NOT EXISTS Customers ("
      + " custId INT AUTO_INCREMENT PRIMARY KEY,"
      + " custName VARCHAR(100) NOT NULL,"
      + " custCity VARCHAR(100) NOT NULL,"
      + " custAge INT NOT NULL,"
      + " custUsername VARCHAR(60) NOT NULL UNIQUE,"
      + " custPassword VARCHAR(255) NOT NULL)",

        "CREATE TABLE IF NOT EXISTS Requests ("
      + " requestId INT AUTO_INCREMENT PRIMARY KEY,"
      + " customerId INT NOT NULL,"
      + " requestType VARCHAR(10) NOT NULL,"
      + " bloodGroup VARCHAR(3) NOT NULL,"
      + " city VARCHAR(100) NOT NULL,"
      + " units INT NOT NULL,"
      + " status VARCHAR(10) NOT NULL DEFAULT 'PENDING',"
      + " createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
      + " FOREIGN KEY (customerId) REFERENCES Customers(custId)) AUTO_INCREMENT=1001",

        "CREATE TABLE IF NOT EXISTS Inventory ("
      + " bloodGroup VARCHAR(3) NOT NULL,"
      + " city VARCHAR(100) NOT NULL,"
      + " units INT NOT NULL,"
      + " PRIMARY KEY (bloodGroup, city))",

        "CREATE TABLE IF NOT EXISTS ActivityLog ("
      + " logId INT AUTO_INCREMENT PRIMARY KEY,"
      + " message VARCHAR(255) NOT NULL,"
      + " createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)"
    };

    public static boolean create() {
        try (Connection con = DBConnection.getConnection(); Statement st = con.createStatement()) {
            for (int i = 0; i < TABLES.length; i++) st.executeUpdate(TABLES[i]);
            return true;
        } catch (SQLException e) {
            System.out.println("Database setup error: " + e.getMessage());
            return false;
        }
    }
}
