package view;

import utils.DBConnect;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardView extends JPanel {

    private String tenDangNhap;
    private String viTri;
    private double ovr;
    private String avatarPath;

    private JLabel lblAvatar;

    public DashboardView(String tenDangNhap, String viTri, double ovr, String avatarPath) {
        this.tenDangNhap = tenDangNhap;
        this.viTri = viTri;
        this.ovr = ovr;
        this.avatarPath = avatarPath;

        // Bố cục chính chia làm 2 cột (Trái: Profile, Phải: Biểu đồ)
        setLayout(new GridLayout(1, 2, 30, 0));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // Thêm 2 khối panel vào
        add(createProfilePanel());
        add(createChartPanel());
    }

    // ==========================================
    // 1. GIAO DIỆN CỘT TRÁI (PROFILE CÁ NHÂN)
    // ==========================================
    private JPanel createProfilePanel() {
        GenZTheme.PanelNoiKhoi panel = new GenZTheme.PanelNoiKhoi(20);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(50, 20, 20, 20));

        // Khởi tạo ô Avatar có tính năng click
        lblAvatar = new JLabel(avatarPath == null || avatarPath.isEmpty() ? "CHỌN ẢNH" : "");
        lblAvatar.setPreferredSize(new Dimension(180, 180));
        lblAvatar.setMaximumSize(new Dimension(180, 180));
        lblAvatar.setHorizontalAlignment(SwingConstants.CENTER);
        lblAvatar.setVerticalAlignment(SwingConstants.CENTER);
        lblAvatar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAvatar.setForeground(GenZTheme.ACCENT_CYAN);
        lblAvatar.setBorder(BorderFactory.createLineBorder(GenZTheme.ACCENT_CYAN, 2));
        lblAvatar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblAvatar.setToolTipText("Click để thay đổi ảnh đại diện");
        lblAvatar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Load ảnh từ cơ sở dữ liệu nếu có
        hienThiAnhAvatar(avatarPath);

        // Bắt sự kiện click để đổi ảnh
        lblAvatar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                chonVaLuuAvatar(tenDangNhap);
            }
        });

        // Tên cầu thủ
        JLabel lblName = new JLabel(tenDangNhap.toUpperCase());
        lblName.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblName.setForeground(GenZTheme.ACCENT_CYAN);
        lblName.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Vị trí thi đấu
        JLabel lblPos = new JLabel("Vị trí: " + viTri);
        lblPos.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblPos.setForeground(Color.GRAY);
        lblPos.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Tiêu đề Rank
        JLabel lblTitleRank = new JLabel("HẠNG NĂNG LỰC");
        lblTitleRank.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitleRank.setForeground(Color.WHITE);
        lblTitleRank.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Chữ Rank To
        JLabel lblRank = new JLabel(getTierString(ovr));
        lblRank.setFont(new Font("Segoe UI", Font.BOLD, 55));
        lblRank.setForeground(getTierColor(ovr));
        lblRank.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Ép các thành phần vào Panel có khoảng cách chuẩn
        panel.add(lblAvatar);
        panel.add(Box.createVerticalStrut(25));
        panel.add(lblName);
        panel.add(Box.createVerticalStrut(5));
        panel.add(lblPos);
        panel.add(Box.createVerticalStrut(40));
        panel.add(lblTitleRank);
        panel.add(Box.createVerticalStrut(10));
        panel.add(lblRank);

        return panel;
    }

    // ==========================================
    // 2. GIAO DIỆN CỘT PHẢI (BIỂU ĐỒ ĐIỂM DANH)
    // ==========================================
    private JPanel createChartPanel() {
        GenZTheme.PanelNoiKhoi panel = new GenZTheme.PanelNoiKhoi(20);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("TỶ LỆ RA SÂN CỦA BẠN", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        panel.add(lblTitle, BorderLayout.NORTH);

        DefaultPieDataset dataset = new DefaultPieDataset();
        int daDa = 0;
        int baoNghi = 0;

        // Truy vấn dữ liệu lịch sử của cầu thủ đang đăng nhập
        try (Connection conn = DBConnect.getConnection()) {
            String sql = "SELECT TrangThai, COUNT(*) as SoLuong FROM LichSuDiemDanh WHERE TenCauThu = ? GROUP BY TrangThai";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tenDangNhap);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String tt = rs.getString("TrangThai");
                int sl = rs.getInt("SoLuong");
                if ("Tham gia".equals(tt)) daDa = sl;
                else baoNghi = sl;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        String keyDa = "Đã đá (" + daDa + " trận)";
        String keyNghi = "Báo nghỉ (" + baoNghi + " trận)";
        String keyNull = "Chưa có dữ liệu";

        if (daDa == 0 && baoNghi == 0) {
            dataset.setValue(keyNull, 1);
        } else {
            dataset.setValue(keyDa, daDa);
            dataset.setValue(keyNghi, baoNghi);
        }

        // Tạo biểu đồ 3D nhẹ
        JFreeChart chart = ChartFactory.createPieChart("", dataset, true, true, false);
        chart.setBackgroundPaint(new Color(30, 39, 46)); // Đồng bộ nền tối

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(new Color(30, 39, 46));
        plot.setOutlinePaint(null); // Xóa viền

        // Cài đặt màu cho từng hạng mục
        plot.setSectionPaint(keyDa, new Color(46, 213, 115)); // Xanh lá
        plot.setSectionPaint(keyNghi, new Color(255, 71, 87)); // Đỏ
        plot.setSectionPaint(keyNull, Color.GRAY); // Xám
        plot.setLabelBackgroundPaint(Color.WHITE);

        // Đổi màu chú thích (Legend) bên dưới
        chart.getLegend().setBackgroundPaint(new Color(30, 39, 46));
        chart.getLegend().setItemPaint(Color.WHITE);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setOpaque(false);
        chartPanel.setBackground(new Color(30, 39, 46));

        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    // ==========================================
    // 3. THUẬT TOÁN XỬ LÝ ẢNH AVATAR
    // ==========================================
    private void chonVaLuuAvatar(String username) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Chọn ảnh đại diện cực ngầu của bạn");
        fileChooser.setFileFilter(new FileNameExtensionFilter("Hình ảnh (JPG, PNG)", "jpg", "jpeg", "png"));

        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File sourceFile = fileChooser.getSelectedFile();

            try {
                // Tạo thư mục "avatars" bên trong thư mục "images" nếu chưa có
                File avatarDir = new File("images/avatars");
                if (!avatarDir.exists()) {
                    avatarDir.mkdirs();
                }

                // Lấy đuôi file và đổi tên để không bị trùng
                String fileName = sourceFile.getName();
                String ext = fileName.substring(fileName.lastIndexOf("."));
                File destFile = new File(avatarDir, "avatar_" + username + ext);

                // Copy ảnh vào hệ thống của App
                Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                // Lưu đường dẫn ảnh vào Database
                String duongDanMoi = destFile.getPath().replace("\\", "/");
                capNhatAvatarSQL(username, duongDanMoi);

                // Load lại ảnh lên giao diện ngay lập tức
                hienThiAnhAvatar(duongDanMoi);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi khi lưu ảnh: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void capNhatAvatarSQL(String username, String path) {
        try (Connection conn = DBConnect.getConnection()) {
            String sql = "UPDATE CauThu SET AvatarPath = ? WHERE TenCauThu = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, path);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void hienThiAnhAvatar(String path) {
        if (path == null || path.isEmpty()) {
            lblAvatar.setText("CHỌN ẢNH");
            lblAvatar.setIcon(null);
            return;
        }
        try {
            ImageIcon icon = new ImageIcon(path);
            if (icon.getImageLoadStatus() == MediaTracker.ERRORED) {
                lblAvatar.setText("LỖI ẢNH");
                return;
            }
            // Thu phóng ảnh cho vừa chuẩn tỷ lệ khung hình 180x180
            Image img = icon.getImage().getScaledInstance(180, 180, Image.SCALE_SMOOTH);
            lblAvatar.setIcon(new ImageIcon(img));
            lblAvatar.setText(""); // Ẩn chữ đi
        } catch (Exception e) {
            lblAvatar.setText("CHỌN ẢNH");
        }
    }

    // ==========================================
    // 4. HÀM PHỤ TRỢ (TÍNH RANK VÀ MÀU SẮC)
    // ==========================================
    private String getTierString(double ovr) {
        if (ovr >= 9.5) return "Rank S";
        if (ovr >= 8.5) return "Rank A+";
        if (ovr >= 7.5) return "Rank A";
        if (ovr >= 6.5) return "Rank A-";
        return "Rank B";
    }

    private Color getTierColor(double ovr) {
        if (ovr >= 9.5) return new Color(255, 71, 87); // Đỏ (Rank S)
        if (ovr >= 8.5) return new Color(255, 165, 2); // Cam (Rank A+)
        if (ovr >= 7.5) return new Color(46, 213, 115); // Xanh lá (Rank A)
        if (ovr >= 6.5) return new Color(112, 161, 255); // Xanh dương (Rank A-)
        return Color.WHITE; // Trắng (Rank B)
    }
}