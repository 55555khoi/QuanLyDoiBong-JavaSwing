package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import utils.DBConnect; // Chờ em sửa lại cho đúng file kết nối DB của Khôi

public class TaiKhoanDAO {

    // --- HÀM CHÍNH: KIỂM TRA ĐĂNG NHẬP TRỰC TIẾP TỪ DATABASE ---
    // Trả về: role (int) nếu đúng, -1 nếu sai
    public int checkLogin(String username, String password) {

        // Đoạn code SQL này cực kỳ bảo mật, đi tìm chính xác mật khẩu thật
        String sql = "SELECT Role FROM TaiKhoan WHERE Username = ? AND Password = ?";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // Nếu tìm thấy, trả về quyền (Role)
                    return rs.getInt("Role");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Không tìm thấy tài khoản hoặc mật khẩu
        return -1;
    }
}