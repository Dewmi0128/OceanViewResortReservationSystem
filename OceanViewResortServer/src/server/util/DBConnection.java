package server.util;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static Connection connection;

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {

            // Ensure data folder exists
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                if (!created) {
                    throw new SQLException("Could not create data folder: " + dataDir.getAbsolutePath());
                }
            }

            String dbPath = new File(dataDir, "ocean_view_resort.db").getAbsolutePath();
            String url = "jdbc:sqlite:" + dbPath;

            connection = DriverManager.getConnection(url);
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) {}
        }
    }
}