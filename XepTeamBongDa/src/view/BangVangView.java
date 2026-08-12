package view;

import utils.DBConnect;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;

public class BangVangView extends JPanel {

    private JTable tableRanking;
    private DefaultTableModel tableModel;
    private JComboBox<String> cbThang;
    private int userRole;
    private int currentYear;

    // --- KHAI BÁO CÁC BIẾN CHỨA ICON 1 LẦN ĐỂ CHỐNG GIẬT LAG KHI CUỘN BẢNG ---
    private ImageIcon icTop1, icTop2, icTop3;
    private ImageIcon icStar, icFire, icCheck, icFlash, icDown;

    public BangVangView(int role) {
        this.userRole = role;
        this.currentYear = LocalDate.now().getYear();

        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- TẢI TOÀN BỘ ICON (Chỉ tải 1 lần khi mở tab) ---
        icTop1 = taoIcon("images/top1.png", 24, 24);
        icTop2 = taoIcon("images/top2.png", 24, 24);
        icTop3 = taoIcon("images/top3.png", 24, 24);

        icStar = taoIcon("images/star.png", 20, 20);
        icFire = taoIcon("images/fire1.png", 20, 20);
        icCheck = taoIcon("images/check.png", 20, 20);
        icFlash = taoIcon("images/flash.png", 20, 20);
        icDown = taoIcon("images/down.png", 20, 20);

        // --- GIAO DIỆN TOP PANEL ---
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel lblTitle = new JLabel("BẢNG VÀNG - RANKING HÀNG THÁNG", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(254, 202, 87));
        lblTitle.setIcon(taoIcon("images/cup.png", 30, 30)); // Icon cúp vàng cho tiêu đề
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        filterPanel.setOpaque(false);

        JLabel lblChonThang = new JLabel("Chọn tháng:");
        lblChonThang.setForeground(Color.WHITE);
        lblChonThang.setFont(new Font("Segoe UI", Font.BOLD, 15));

        String[] months = new String[12];
        for (int i = 0; i < 12; i++) months[i] = "Tháng " + (i + 1);
        cbThang = new JComboBox<>(months);
        cbThang.setPreferredSize(new Dimension(120, 40));
        cbThang.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cbThang.setBackground(new Color(30, 39, 46));
        cbThang.setForeground(Color.WHITE);
        cbThang.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        cbThang.addActionListener(e -> taiDuLieuBangXepHang());
// Đổi màu nền tối cho ComboBox
        cbThang.setBackground(new Color(20, 25, 35));
        cbThang.setForeground(Color.WHITE);
        cbThang.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cbThang.setFocusable(false);
        cbThang.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 255), 1));

        // Xử lý menu xổ xuống
        cbThang.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(new javax.swing.border.EmptyBorder(8, 10, 8, 10));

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
        GenZTheme.ButtonNoiKhoi btnRefresh = new GenZTheme.ButtonNoiKhoi("LÀM MỚI", null);
        btnRefresh.setPreferredSize(new Dimension(130, 40));
        btnRefresh.setForeground(GenZTheme.ACCENT_CYAN);
        btnRefresh.addActionListener(e -> taiDuLieuBangXepHang());

        filterPanel.add(lblChonThang);
        filterPanel.add(cbThang);
        filterPanel.add(btnRefresh);
        topPanel.add(filterPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // --- GIAO DIỆN BẢNG DỮ LIỆU ---
        GenZTheme.PanelNoiKhoi tableContainer = new GenZTheme.PanelNoiKhoi(25);
        tableContainer.setLayout(new BorderLayout());
        tableContainer.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] columns = {"TOP", "TÊN CẦU THỦ", "HẠNG (RANK)", "ĐÁ THÁNG NÀY", "ĐÁNH GIÁ"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        tableRanking = new JTable(tableModel);
        tableRanking.setBackground(GenZTheme.SHADOW_DARK);
        tableRanking.setForeground(Color.WHITE);
        tableRanking.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tableRanking.setRowHeight(40);
        tableRanking.setSelectionBackground(GenZTheme.ACCENT_CYAN);
        tableRanking.setSelectionForeground(Color.BLACK);
        tableRanking.setShowGrid(false);
        tableRanking.setIntercellSpacing(new Dimension(0, 0));

        JTableHeader header = tableRanking.getTableHeader();
        header.setBackground(new Color(20, 25, 35));
        header.setForeground(new Color(254, 202, 87));
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setPreferredSize(new Dimension(header.getWidth(), 45));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, GenZTheme.ACCENT_CYAN));

        // Mặc định căn giữa tất cả các cột
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tableRanking.getColumnCount(); i++) {
            tableRanking.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // =========================================================
        // THUẬT TOÁN TỰ ĐỘNG GẮN ICON VÀO CỘT 0 (TOP)
        // =========================================================
        tableRanking.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                String text = value != null ? value.toString() : "";

                if (text.equals("TOP 1")) label.setIcon(icTop1);
                else if (text.equals("TOP 2")) label.setIcon(icTop2);
                else if (text.equals("TOP 3")) label.setIcon(icTop3);
                else label.setIcon(null); // Xóa icon ở các Top bên dưới

                return label;
            }
        });

        // =========================================================
        // THUẬT TOÁN TỰ ĐỘNG GẮN ICON VÀO CỘT 4 (ĐÁNH GIÁ)
        // =========================================================
        tableRanking.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(SwingConstants.CENTER);
                String text = value != null ? value.toString() : "";

                if (text.equals("Gánh Team")) label.setIcon(icStar);
                else if (text.equals("Khét lẹt")) label.setIcon(icFire);
                else if (text.equals("Trụ cột")) label.setIcon(icCheck);
                else if (text.equals("Tiềm năng")) label.setIcon(icFlash);
                else if (text.equals("Cần cố gắng")) label.setIcon(icDown);
                else label.setIcon(null);

                return label;
            }
        });

        tableRanking.getColumnModel().getColumn(0).setPreferredWidth(80);
        tableRanking.getColumnModel().getColumn(1).setPreferredWidth(230);
        tableRanking.getColumnModel().getColumn(2).setPreferredWidth(150);
        tableRanking.getColumnModel().getColumn(3).setPreferredWidth(150);
        tableRanking.getColumnModel().getColumn(4).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(tableRanking);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(GenZTheme.SHADOW_DARK);

        tableContainer.add(scrollPane, BorderLayout.CENTER);
        add(tableContainer, BorderLayout.CENTER);

        taiDuLieuBangXepHang();
    }

    private String getTierString(double ovr) {
        if (ovr >= 9.5) return "Rank S";
        if (ovr >= 8.5) return "Rank A+";
        if (ovr >= 7.5) return "Rank A";
        if (ovr >= 6.5) return "Rank A-";
        return "Rank B";
    }

    private void taiDuLieuBangXepHang() {
        tableModel.setRowCount(0);
        int selectedMonth = cbThang.getSelectedIndex() + 1;
        String sql = "SELECT c.TenCauThu, c.OVR, SUM(CASE WHEN l.TrangThai = N'Tham gia' THEN 1 ELSE 0 END) AS SoTranThangNay FROM CauThu c LEFT JOIN LichSuDiemDanh l ON c.TenCauThu = l.TenCauThu AND MONTH(l.NgayDa) = ? AND YEAR(l.NgayDa) = ? GROUP BY c.TenCauThu, c.OVR ORDER BY c.OVR DESC, SoTranThangNay DESC";

        try (Connection conn = DBConnect.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedMonth); ps.setInt(2, currentYear);
            try (ResultSet rs = ps.executeQuery()) {
                int top = 1;
                while (rs.next()) {
                    String ten = rs.getString("TenCauThu");
                    double ovr = rs.getDouble("OVR");
                    int soTran = rs.getInt("SoTranThangNay");

                    // CHỈ NẠP CHỮ THUẦN VÀO BẢNG
                    String danhGia;
                    if (ovr >= 9.5) danhGia = "Gánh Team";
                    else if (ovr >= 8.5) danhGia = "Khét lẹt";
                    else if (ovr >= 7.5) danhGia = "Trụ cột";
                    else if (ovr >= 6.5) danhGia = "Tiềm năng";
                    else danhGia = "Cần cố gắng";

                    String hang = String.valueOf(top);
                    if (top == 1) hang = "TOP 1";
                    if (top == 2) hang = "TOP 2";
                    if (top == 3) hang = "TOP 3";

                    // Dữ liệu chữ sẽ được CustomRenderer ở trên quét qua và gắn icon tương ứng
                    tableModel.addRow(new Object[]{ hang, ten, getTierString(ovr), soTran + " trận", danhGia });
                    top++;
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    // --- HÀM PHỤ TRỢ ---
    private ImageIcon taoIcon(String path, int width, int height) {
        try {
            ImageIcon originalIcon = new ImageIcon(path);
            if (originalIcon.getImageLoadStatus() == MediaTracker.ERRORED) {
                return null;
            }
            Image scaledImage = originalIcon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaledImage);
        } catch (Exception e) {
            return null;
        }
    }
}