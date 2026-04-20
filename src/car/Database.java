package car;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = "jdbc:sqlite:database/carrental.db";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(URL);
            initDatabase(conn);
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("Database Connection Error: " + e.getMessage());
        }
        return conn;
    }

    private static void initDatabase(Connection conn) {
        String sqlCarReg = "CREATE TABLE IF NOT EXISTS car_reg (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "car_reg TEXT NOT NULL, " +
                "make TEXT NOT NULL, " +
                "model TEXT NOT NULL, " +
                "available TEXT NOT NULL" +
                ");";

        String sqlCustomer = "CREATE TABLE IF NOT EXISTS customer (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "cust_id TEXT NOT NULL, " +
                "name TEXT NOT NULL, " +
                "address TEXT NOT NULL, " +
                "mobile INTEGER NOT NULL" +
                ");";

        String sqlRental = "CREATE TABLE IF NOT EXISTS rental (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "car_id TEXT NOT NULL, " +
                "cust_id TEXT NOT NULL, " +
                "fee INTEGER NOT NULL, " +
                "date TEXT NOT NULL, " +
                "due TEXT NOT NULL" +
                ");";

        String sqlReturnCar = "CREATE TABLE IF NOT EXISTS returncar (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "car_id TEXT NOT NULL, " +
                "cust_id TEXT NOT NULL, " +
                "return_date TEXT NOT NULL, " +
                "elp INTEGER NOT NULL, " +
                "fine INTEGER NOT NULL" +
                ");";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlCarReg);
            stmt.execute(sqlCustomer);
            stmt.execute(sqlRental);
            stmt.execute(sqlReturnCar);
        } catch (SQLException e) {
            System.err.println("Database Initialization Error: " + e.getMessage());
        }
    }
}
