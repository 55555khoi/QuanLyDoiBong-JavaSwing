package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import model.CauThu;
import utils.DBConnect;

public class CauThuDAO {

    // --- HÀM 1: Lấy danh sách anh em đi đá tuần này (Để chạy thuật toán) ---
    public List<CauThu> getDanhSachDiDa() {
        List<CauThu> list = new ArrayList<>();
        String sql = "SELECT * FROM CauThu ORDER BY OVR DESC";
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CauThu ct = new CauThu();
                ct.setMaCauThu(rs.getInt("MaCauThu"));
                ct.setTenCauThu(rs.getString("TenCauThu"));
                ct.setViTri(rs.getString("ViTri"));
                ct.setDiemGoc(rs.getDouble("DiemGoc"));
                ct.setPhongDo(rs.getDouble("PhongDo"));
                ct.setThamGiaTuanNay(rs.getBoolean("ThamGiaTuanNay"));

                list.add(ct);
            }
        } catch (Exception e) {
            System.out.println("Lỗi lấy danh sách đi đá: " + e.getMessage());
        }
        return list;
    }

    // --- HÀM 2: Lấy TẤT CẢ anh em (Để hiển thị lên Bảng quản lý) ---
    public List<CauThu> getAllCauThu() {
        List<CauThu> list = new ArrayList<>();
        String sql = "SELECT * FROM CauThu";

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CauThu ct = new CauThu();
                ct.setMaCauThu(rs.getInt("MaCauThu"));
                ct.setTenCauThu(rs.getString("TenCauThu"));
                ct.setViTri(rs.getString("ViTri"));
                ct.setDiemGoc(rs.getDouble("DiemGoc"));
                ct.setPhongDo(rs.getDouble("PhongDo"));
                ct.setThamGiaTuanNay(rs.getBoolean("ThamGiaTuanNay"));
                list.add(ct);
            }
        } catch (Exception e) {
            System.out.println("Lỗi lấy toàn bộ danh sách: " + e.getMessage());
        }
        return list;
    }
} // <-- ĐÂY LÀ DẤU NGOẶC ĐÓNG CỦA CLASS CAUTHUDAO