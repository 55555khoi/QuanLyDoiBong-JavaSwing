package service;

import dao.CauThuDAO;
import model.CauThu;

import java.util.ArrayList;
import java.util.List;

public class KiemTraThuatToan {
    public static void main(String[] args) {
        CauThuDAO dao = new CauThuDAO();

        // 1. Lấy danh sách anh em từ SQL
        List<CauThu> danhSach = dao.getDanhSachDiDa();
        if (danhSach == null || danhSach.isEmpty()) {
            System.out.println("Không có cầu thủ nào trong danh sách đi đá!");
            return;
        }
        System.out.println("Tổng số anh em đi đá tuần này: " + danhSach.size() + " người\n");

        // 2. Sắp xếp danh sách từ Giỏi nhất đến Yếu nhất dựa vào OVR
        danhSach.sort((c1, c2) -> Double.compare(c2.getOVR(), c1.getOVR()));

        // 3. Khởi tạo 3 Đội
        List<CauThu> teamA = new ArrayList<>();
        List<CauThu> teamB = new ArrayList<>();
        List<CauThu> teamC = new ArrayList<>();

        // 4. THUẬT TOÁN SNAKE DRAFT CHUẨN CHO 3 ĐỘI (Cân bằng tuyệt đối)
        int soDoi = 3;
        for (int i = 0; i < danhSach.size(); i++) {
            CauThu ct = danhSach.get(i);

            // Tính chu kỳ zíc-zắc (Vòng đi: 0 -> 1 -> 2, Vòng lại: 2 -> 1 -> 0)
            int vong = i / soDoi;
            int viTriTrongVong = i % soDoi;
            int teamId;

            if (vong % 2 == 0) {
                teamId = viTriTrongVong;
            } else {
                teamId = soDoi - 1 - viTriTrongVong;
            }

            // Phân bổ vào các team tương ứng
            if (teamId == 0) {
                teamA.add(ct);
            } else if (teamId == 1) {
                teamB.add(ct);
            } else {
                teamC.add(ct);
            }
        }

        // 5. In kết quả ra màn hình để kiểm chứng
        inDoiHinh("TEAM A", teamA);
        inDoiHinh("TEAM B", teamB);
        inDoiHinh("TEAM C", teamC);
    }

    // Hàm phụ trợ để tính tổng điểm và in ra cho đẹp
    private static void inDoiHinh(String tenTeam, List<CauThu> team) {
        System.out.println("========== " + tenTeam + " ==========");
        double tongOVR = 0;
        for (CauThu ct : team) {
            System.out.println("- " + ct.toString());
            tongOVR += ct.getOVR();
        }
        System.out.printf(">> TỔNG ĐIỂM ĐỘI: %.1f\n\n", tongOVR);
    }
}