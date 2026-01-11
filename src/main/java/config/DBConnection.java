package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:sqlserver://localhost\\SQLEXPRESS:1433;databaseName=QLDIEMTHPT;encrypt=false";
    private static final String USER = "sa";
    private static final String PASS = "191004";


    public static Connection getConnection() {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            Connection conn = DriverManager.getConnection(URL, USER, PASS);
            return conn;
        } catch (ClassNotFoundException e) {
            System.err.println("Lỗi: Không tìm thấy Driver SQL Server.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Lỗi: Kết nối CSDL thất bại. Vui lòng kiểm tra URL, User, Pass.");
            e.printStackTrace();
        }
        return null;
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Lỗi: Không thể đóng kết nối CSDL.");
                e.printStackTrace();
            }
        }
    }
}