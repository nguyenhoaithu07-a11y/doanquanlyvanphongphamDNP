package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Lớp kết nối tới Microsoft SQL Server
 */
public class DBConnection {

    private static final String SERVER_NAME = "localhost";
    private static final String PORT = "1433";
    private static final String DB_NAME = "QuanLyVanPhongPham";
    private static final String USER = "sa";
    private static final String PASSWORD = "214204"; // Thay mật khẩu sa của máy bạn

    private static final String URL = "jdbc:sqlserver://" + SERVER_NAME + ":" + PORT
            + ";databaseName=" + DB_NAME
            + ";encrypt=true;trustServerCertificate=true;";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "Thiếu thư viện mssql-jdbc!\n" + e.getMessage(),
                    "Lỗi Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Lỗi kết nối SQL Server!\n" + e.getMessage(),
                    "Lỗi CSDL", JOptionPane.ERROR_MESSAGE);
        }
        return conn;
    }
}