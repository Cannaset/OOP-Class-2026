import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/db_mahasiswa";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS mahasiswa ("
                   + "id INT AUTO_INCREMENT PRIMARY KEY, "
                   + "nim VARCHAR(20) NOT NULL UNIQUE, "
                   + "nama VARCHAR(100) NOT NULL, "
                   + "jurusan VARCHAR(100) NOT NULL"
                   + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}