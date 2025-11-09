import java.sql.*;

public class DbConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/chatdb"; // Database name
    private static final String USER = "root";   // Change if needed
    private static final String PASS = "";       // Leave blank if no password

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Works for mysql-connector-j-8.x/9.x
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Optional: To verify connection manually
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Connected to MySQL successfully!");
        } catch (SQLException e) {
            System.out.println("❌ Database connection failed!");
            e.printStackTrace();
        }
    }
}
