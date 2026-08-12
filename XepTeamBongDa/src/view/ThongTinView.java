package view;

import utils.DBConnect;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.IsoFields;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;

public class ThongTinView extends JPanel {
    private JPanel pnlThamGia, pnlNghi;
    private JComboBox<NgayDaItem> cbNgayDa;
    private int userRole;
    private boolean isComboLoading = false;

    // Lớp phụ trợ để hiển thị Ngày đẹp trên ComboBox
    class NgayDaItem {
        String sqlDate;
        String displayTitle;

        public NgayDaItem(String sqlDate, String displayTitle) {
            this.sqlDate = sqlDate;
            this.displayTitle = displayTitle;
        }

        @Override
        public String toString() {
            return displayTitle;
        }
    }

    public ThongTinView(int role) {
        this.userRole = role;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- TOP PANEL ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lblTitle = new JLabel("QUẢN LÝ LỊCH SỬ ĐIỂM DANH", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(GenZTheme.ACCENT_CYAN);
        lblTitle.setIcon(taoIcon("images/quanly.png", 30, 30));
        topPanel.add(lblTitle, BorderLayout.NORTH);

        // Thanh công cụ điều khiển
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        controlPanel.setOpaque(false);

        JLabel lblChonNgay = new JLabel("Chọn trận đấu:");
        lblChonNgay.setForeground(Color.WHITE);
        lblChonNgay.setFont(new Font("Segoe UI", Font.BOLD, 14));

        cbNgayDa = new JComboBox<>();
        cbNgayDa.setPreferredSize(new Dimension(250, 35));
        cbNgayDa.setFont(new Font("Segoe UI", Font.BOLD, 14));

        // --- CUSTOM GIAO DIỆN TỐI CHO COMBOBOX ---
        cbNgayDa.setBackground(new Color(20, 25, 35));
        cbNgayDa.setForeground(Color.WHITE);
        cbNgayDa.setFocusable(false);
        cbNgayDa.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 255), 1)); // Viền Cyan

        cbNgayDa.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(new EmptyBorder(8, 10, 8, 10));
                if (isSelected) {
                    label.setBackground(new Color(0, 200, 255)); // Highlight Cyan
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(new Color(20, 25, 35)); // Nền tối
                    label.setForeground(Color.WHITE);
                }
                return label;
            }
        });

        cbNgayDa.addActionListener(e -> {
            if (!isComboLoading && cbNgayDa.getSelectedItem() != null) {
                taiDuLieuDiemDanh(((NgayDaItem) cbNgayDa.getSelectedItem()).sqlDate);
            }
        });

        GenZTheme.ButtonNoiKhoi btnTaoTranMoi = new GenZTheme.ButtonNoiKhoi("TẠO TRẬN ĐÁ TỚI", null);
        btnTaoTranMoi.setForeground(new Color(46, 213, 115));
        btnTaoTranMoi.setPreferredSize(new Dimension(200, 35));
        btnTaoTranMoi.setIcon(taoIcon("images/add.png", 20, 20));
        btnTaoTranMoi.addActionListener(e -> taoDanhSachTranMoi());

        GenZTheme.ButtonNoiKhoi btnXuatBaoCao = new GenZTheme.ButtonNoiKhoi("XUẤT BÁO CÁO", null);
        btnXuatBaoCao.setForeground(new Color(254, 202, 87));
        btnXuatBaoCao.setPreferredSize(new Dimension(170, 35));
        btnXuatBaoCao.setIcon(taoIcon("images/excel.png", 20, 20));
        btnXuatBaoCao.addActionListener(e -> xuatFileBaoCao());

        controlPanel.add(lblChonNgay);
        controlPanel.add(cbNgayDa);

        if (role >= 2) {
            controlPanel.add(btnTaoTranMoi);
        }
        controlPanel.add(btnXuatBaoCao);

        topPanel.add(controlPanel, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // --- CENTER PANEL (2 CỘT) ---
        JPanel columnsPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        columnsPanel.setOpaque(false);

        pnlThamGia = createListPanel();
        pnlNghi = createListPanel();

        columnsPanel.add(createColumn("ĐÁ TRẬN NÀY", taoIcon("images/check1.png", 24, 24), new Color(46, 213, 115), pnlThamGia));
        columnsPanel.add(createColumn("BÁO NGHỈ", taoIcon("images/cancel.png", 24, 24), new Color(255, 71, 87), pnlNghi));

        add(columnsPanel, BorderLayout.CENTER);

        loadDanhSachCacTranDaDa();
    }

    private void taoDanhSachTranMoi() {
        LocalDate nextSunday = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
        String sqlDate = nextSunday.toString();
        int tuan = nextSunday.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
        String displayDate = nextSunday.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " (Tuần " + tuan + ")";

        int confirm = JOptionPane.showConfirmDialog(this, "Tạo danh sách điểm danh cho trận: " + displayDate + "?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnect.getConnection()) {
                String sql = "INSERT INTO LichSuDiemDanh (NgayDa, TenCauThu, TrangThai) " +
                        "SELECT ?, TenCauThu, N'Tham gia' FROM CauThu " +
                        "WHERE TenCauThu NOT IN (SELECT TenCauThu FROM LichSuDiemDanh WHERE NgayDa = ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, sqlDate);
                    ps.setString(2, sqlDate);
                    int rows = ps.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "Đã khởi tạo thành công danh sách trận mới!");
                        loadDanhSachCacTranDaDa();
                    } else {
                        JOptionPane.showMessageDialog(this, "Trận đấu này đã được tạo từ trước rồi!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    private void loadDanhSachCacTranDaDa() {
        isComboLoading = true;
        cbNgayDa.removeAllItems();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT NgayDa FROM LichSuDiemDanh ORDER BY NgayDa DESC");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String sqlDate = rs.getString("NgayDa");
                LocalDate date = LocalDate.parse(sqlDate);
                int tuan = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR);
                String display = date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + " (Tuần " + tuan + ")";
                cbNgayDa.addItem(new NgayDaItem(sqlDate, display));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        isComboLoading = false;

        if (cbNgayDa.getItemCount() > 0) {
            cbNgayDa.setSelectedIndex(0);
            taiDuLieuDiemDanh(((NgayDaItem) cbNgayDa.getSelectedItem()).sqlDate);
        }
    }

    private void taiDuLieuDiemDanh(String sqlDate) {
        pnlThamGia.removeAll();
        pnlNghi.removeAll();
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT TenCauThu, TrangThai FROM LichSuDiemDanh WHERE NgayDa = ?")) {
            ps.setString(1, sqlDate);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ten = rs.getString("TenCauThu");
                    String trangThai = rs.getString("TrangThai");
                    themCauThuVaoCot(ten, trangThai, sqlDate);
                }
            }
            pnlThamGia.revalidate();
            pnlThamGia.repaint();
            pnlNghi.revalidate();
            pnlNghi.repaint();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void themCauThuVaoCot(String ten, String trangThai, String sqlDate) {
        JPanel pnlPlayer = new JPanel(new BorderLayout());
        pnlPlayer.setOpaque(false);
        pnlPlayer.setMaximumSize(new Dimension(500, 45));
        pnlPlayer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, GenZTheme.SHADOW_LIGHT), new EmptyBorder(10, 10, 10, 10)
        ));

        JLabel lblTen = new JLabel(ten);
        lblTen.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTen.setForeground(Color.WHITE);
        pnlPlayer.add(lblTen, BorderLayout.CENTER);

        if (userRole >= 2) {
            JButton btnDoi = new JButton(trangThai.equals("Tham gia") ? "Báo Nghỉ" : "Gọi Đá");

            // --- CUSTOM NÚT BẤM CHO TỆP MÀU VỚI GIAO DIỆN ---
            btnDoi.setBackground(new Color(20, 25, 35));
            btnDoi.setFocusPainted(false);
            btnDoi.setContentAreaFilled(false);
            btnDoi.setOpaque(true);
            btnDoi.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (trangThai.equals("Tham gia")) {
                btnDoi.setForeground(new Color(255, 71, 87));
                btnDoi.setBorder(BorderFactory.createLineBorder(new Color(255, 71, 87), 1)); // Viền đỏ
            } else {
                btnDoi.setForeground(new Color(46, 213, 115));
                btnDoi.setBorder(BorderFactory.createLineBorder(new Color(46, 213, 115), 1)); // Viền xanh
            }

            btnDoi.addActionListener(e -> capNhatTrangThaiLichSu(ten, sqlDate, trangThai.equals("Tham gia") ? "Nghỉ" : "Tham gia"));
            pnlPlayer.add(btnDoi, BorderLayout.EAST);
        }

        if (trangThai != null && trangThai.equals("Tham gia")) pnlThamGia.add(pnlPlayer);
        else pnlNghi.add(pnlPlayer);
    }

    private void capNhatTrangThaiLichSu(String ten, String sqlDate, String trangThaiMoi) {
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE LichSuDiemDanh SET TrangThai = ? WHERE TenCauThu = ? AND NgayDa = ?")) {
            ps.setString(1, trangThaiMoi);
            ps.setString(2, ten);
            ps.setString(3, sqlDate);
            ps.executeUpdate();
            taiDuLieuDiemDanh(sqlDate);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private String getTierString(double ovr) {
        if (ovr >= 9.5) return "S";
        if (ovr >= 8.5) return "A+";
        if (ovr >= 7.5) return "A";
        if (ovr >= 6.5) return "A-";
        return "B";
    }

    private void xuatFileBaoCao() {
        if (cbNgayDa.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Không có dữ liệu trận đấu nào để xuất báo cáo!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        NgayDaItem selectedItem = (NgayDaItem) cbNgayDa.getSelectedItem();

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu báo cáo Excel điểm danh");
        fileChooser.setSelectedFile(new File("BaoCaoDiemDanh_" + selectedItem.sqlDate + ".csv"));

        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().endsWith(".csv")) file = new File(file.getAbsolutePath() + ".csv");

            try (PrintWriter pw = new PrintWriter(file, "UTF-8")) {
                pw.write('\ufeff'); // BOM để Excel hiểu Tiếng Việt

                pw.println("Trận Đấu;Tên Cầu Thủ;Rank;Trạng Thái;Đã Đá;Nghỉ;Tỷ Lệ Đi Đều;Chi Tiết Ngày Nghỉ");

                try (Connection conn = DBConnect.getConnection()) {
                    HashMap<String, Integer> tongDa = new HashMap<>();
                    HashMap<String, Integer> tongNghi = new HashMap<>();
                    HashMap<String, StringBuilder> ngayNghi = new HashMap<>();

                    String sqlAllHist = "SELECT TenCauThu, NgayDa, TrangThai FROM LichSuDiemDanh ORDER BY NgayDa ASC";
                    try (PreparedStatement psHist = conn.prepareStatement(sqlAllHist);
                         ResultSet rsHist = psHist.executeQuery()) {
                        while (rsHist.next()) {
                            String t = rsHist.getString("TenCauThu");
                            String tt = rsHist.getString("TrangThai");
                            String d = rsHist.getString("NgayDa");

                            tongDa.putIfAbsent(t, 0);
                            tongNghi.putIfAbsent(t, 0);
                            ngayNghi.putIfAbsent(t, new StringBuilder());

                            if ("Tham gia".equals(tt)) {
                                tongDa.put(t, tongDa.get(t) + 1);
                            } else {
                                tongNghi.put(t, tongNghi.get(t) + 1);
                                LocalDate ld = LocalDate.parse(d);
                                String formattedDate = ld.format(DateTimeFormatter.ofPattern("dd/MM"));
                                if (ngayNghi.get(t).length() > 0) ngayNghi.get(t).append(", ");
                                ngayNghi.get(t).append(formattedDate);
                            }
                        }
                    }

                    // ĐÃ FIX: Xóa biến BietDanh khỏi câu lệnh SQL
                    String sqlCurr = "SELECT c.TenCauThu, c.OVR, l.TrangThai " +
                            "FROM CauThu c JOIN LichSuDiemDanh l ON c.TenCauThu = l.TenCauThu " +
                            "WHERE l.NgayDa = ? ORDER BY l.TrangThai DESC, c.TenCauThu ASC";

                    try (PreparedStatement psCurr = conn.prepareStatement(sqlCurr)) {
                        psCurr.setString(1, selectedItem.sqlDate);
                        ResultSet rsCurr = psCurr.executeQuery();
                        while (rsCurr.next()) {
                            String ten = rsCurr.getString("TenCauThu");
                            double ovr = rsCurr.getDouble("OVR");
                            String trangThai = rsCurr.getString("TrangThai");

                            int da = tongDa.getOrDefault(ten, 0);
                            int nghi = tongNghi.getOrDefault(ten, 0);
                            int total = da + nghi;
                            String tyLe = total == 0 ? "0%" : String.format("%.1f%%", (double) da / total * 100);
                            String danhSachNghi = ngayNghi.getOrDefault(ten, new StringBuilder()).toString();
                            if (danhSachNghi.isEmpty()) danhSachNghi = "Không có";

                            String line = String.join(";",
                                    selectedItem.displayTitle,
                                    ten,
                                    getTierString(ovr),
                                    trangThai,
                                    String.valueOf(da),
                                    String.valueOf(nghi),
                                    tyLe,
                                    danhSachNghi
                            );
                            pw.println(line);
                        }
                    }
                }
                JOptionPane.showMessageDialog(this, "Đã xuất báo cáo thành công! Mở file Excel để xem chi tiết.\n" + file.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi xuất file: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(GenZTheme.SHADOW_DARK);
        return panel;
    }

    private JPanel createColumn(String title, ImageIcon icon, Color color, JPanel listPanel) {
        GenZTheme.PanelNoiKhoi panel = new GenZTheme.PanelNoiKhoi(20);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblHeader = new JLabel(title, SwingConstants.CENTER);
        if (icon != null) {
            lblHeader.setIcon(icon);
        }

        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblHeader.setForeground(color);
        lblHeader.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(lblHeader, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(BorderFactory.createLineBorder(GenZTheme.SHADOW_DARK, 2));
        scroll.getViewport().setBackground(GenZTheme.SHADOW_DARK);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private ImageIcon taoIcon(String path, int width, int height) {
        try {
            ImageIcon originalIcon = new ImageIcon(path);
            if (originalIcon.getImageLoadStatus() == MediaTracker.ERRORED) {
                System.out.println("Lỗi load ảnh, có thể sai đường dẫn: " + path);
                return null;
            }
            Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } catch (Exception e) {
            System.out.println("Không tìm thấy ảnh: " + path);
            return null;
        }
    }
}