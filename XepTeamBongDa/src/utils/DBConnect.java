package utils;

import java.sql.Connection;
import java.sql.DriverManager;

public class DBConnect {
    public static Connection getConnection() {
        Connection conn = null;
        try {
            String url = "jdbc:sqlserver://localhost:1433;databaseName=QuanLyDoiBongDB;encrypt=true;trustServerCertificate=true;";
            String user = "sa"; // Hoặc tài khoản SQL của em
            String pass = "123456"; // Mật khẩu SQL của em

            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            conn = DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    // THÊM HÀM NÀY VÀO ĐỂ TEST NHANH
    public static void main(String[] args) {
        System.out.println("Đang thử kết nối đến SQL Server...");
        Connection conn = getConnection();
        
        if (conn != null) {
            System.out.println("✅ KẾT NỐI THÀNH CÔNG! Dữ liệu SQL đã sẵn sàng!");
        } else {
            System.out.println("❌ KẾT NỐI THẤT BẠI! Hãy cuộn lên trên cùng của Terminal để xem lỗi tiếng Anh là gì.");
        }
    }
}