import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection provides JDBC connections to the MySQL database.
 * Customize database URL, username, and password constants here.
 */
public class DBConnection {
    // Database connection details
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/event_management_db?useSSL=false&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "8144975283"; // Default empty password for local MySQL, change if needed

    static {
        try {
            // Load the MySQL Connector/J driver class
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Error: MySQL JDBC Driver not found in classpath. Make sure mysql-connector-j-*.jar is in the library folder.");
            e.printStackTrace();
        }
    }

    /**
     * Obtains a Connection to the database.
     * Ensure to close the connection after usage.
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    /**
     * Test connection method.
     */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("Connection to database established successfully!");
            }
        } catch (SQLException e) {
            System.err.println("Database connection failed. Verify MySQL service is running and credentials are correct.");
            e.printStackTrace();
        }
    }
}
