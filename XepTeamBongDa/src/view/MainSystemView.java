package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

public class MainSystemView extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private String tenDangNhapHienTai, avatarPathSQL;

    public MainSystemView(String username, int role, String ten, String viTri, double ovr, String avatarPath) {
        this.tenDangNhapHienTai = username;
        this.avatarPathSQL = avatarPath;

        setTitle("FC Cột Dọc - Gen Z Edition");
        setSize(1350, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(GenZTheme.BG_COLOR);

// Sửa lại thành:
        String tenHienThi = viTri != null && viTri.equalsIgnoreCase("GK") ? ten + " (GK)" : ten;
        GenZTheme.PanelNoiKhoi sidebar = new GenZTheme.PanelNoiKhoi(30);
        sidebar.setPreferredSize(new Dimension(280, getHeight()));
        sidebar.setLayout(new BorderLayout());
        sidebar.setBorder(new EmptyBorder(25, 20, 25, 20));

        JPanel menuTopPanel = new JPanel();
        menuTopPanel.setLayout(new BoxLayout(menuTopPanel, BoxLayout.Y_AXIS));
        menuTopPanel.setOpaque(false);

        JLabel lblLogo = new JLabel("FC CỘT DỌC", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setForeground(GenZTheme.ACCENT_CYAN);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setBorder(new EmptyBorder(10, 0, 40, 0));
        menuTopPanel.add(lblLogo);

        // THÊM NÚT MENU
        GenZTheme.ButtonNoiKhoi btnDashboard = new GenZTheme.ButtonNoiKhoi("Phòng Thay Đồ", "images/shirt.png");
        GenZTheme.ButtonNoiKhoi btnThongTin = new GenZTheme.ButtonNoiKhoi("Thông tin", "images/info.png");
        GenZTheme.ButtonNoiKhoi btnTeam = new GenZTheme.ButtonNoiKhoi("Team", "images/team.png");
        GenZTheme.ButtonNoiKhoi btnDauTruong = new GenZTheme.ButtonNoiKhoi("Đấu trường", "images/trophy.png");
        GenZTheme.ButtonNoiKhoi btnCaiDat = new GenZTheme.ButtonNoiKhoi("Cài đặt", "images/settings.png");

        setupMenuButton(btnDashboard, menuTopPanel);
        setupMenuButton(btnThongTin, menuTopPanel);
        setupMenuButton(btnTeam, menuTopPanel);
        setupMenuButton(btnDauTruong, menuTopPanel);
        setupMenuButton(btnCaiDat, menuTopPanel);

        sidebar.add(menuTopPanel, BorderLayout.NORTH);

        JPanel menuBottomPanel = new JPanel();
        menuBottomPanel.setLayout(new BoxLayout(menuBottomPanel, BoxLayout.Y_AXIS));
        menuBottomPanel.setOpaque(false);

        GenZTheme.PanelNoiKhoi clockPanel = new GenZTheme.PanelNoiKhoi(15);
        clockPanel.setLayout(new GridLayout(2, 1));
        clockPanel.setBorder(new EmptyBorder(15, 10, 15, 10));
        clockPanel.setMaximumSize(new Dimension(240, 80));

        // KHAI BÁO 2 DÒNG ĐỒNG HỒ CÓ KÈM ICON
        JLabel lblTimeNow = new JLabel("TIME: --:--:--", SwingConstants.CENTER);
        lblTimeNow.setIcon(taoIcon("images/clock.png", 20, 20));
        lblTimeNow.setForeground(GenZTheme.TEXT_WHITE);
        lblTimeNow.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JLabel lblCountdown = new JLabel("Tính toán...", SwingConstants.CENTER);
        lblCountdown.setIcon(taoIcon("images/sandclock.png", 20, 20));
        lblCountdown.setForeground(GenZTheme.ACCENT_CYAN);
        lblCountdown.setFont(new Font("Segoe UI", Font.BOLD, 12));

        clockPanel.add(lblTimeNow);
        clockPanel.add(lblCountdown);
        menuBottomPanel.add(clockPanel);
        menuBottomPanel.add(Box.createVerticalStrut(30));

        JButton btnThoat = new JButton("ĐĂNG XUẤT");
        btnThoat.setBackground(new Color(231, 76, 60));
        btnThoat.setForeground(Color.WHITE);
        btnThoat.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnThoat.setFocusPainted(false); btnThoat.setBorderPainted(false);
        btnThoat.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnThoat.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnThoat.setMaximumSize(new Dimension(240, 50));
        menuBottomPanel.add(btnThoat);

        sidebar.add(menuBottomPanel, BorderLayout.SOUTH);

        JPanel sidebarWrapper = new JPanel(new BorderLayout());
        sidebarWrapper.setOpaque(false);
        sidebarWrapper.setBorder(new EmptyBorder(15, 15, 15, 10));
        sidebarWrapper.add(sidebar, BorderLayout.CENTER);
        add(sidebarWrapper, BorderLayout.WEST);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setOpaque(false);

        // KHAI BÁO CÁC TAB
        mainContentPanel.add(new DashboardView(tenHienThi, viTri, ovr, avatarPathSQL), "Dashboard");
        mainContentPanel.add(new ThongTinView(role), "ThongTin");
        mainContentPanel.add(new XepTeamView(role), "Team");
        mainContentPanel.add(new BangVangView(role), "DauTruong");
        mainContentPanel.add(new CaiDatView(tenDangNhapHienTai, tenHienThi, role), "CaiDat");

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(15, 5, 15, 15));
        contentWrapper.add(mainContentPanel, BorderLayout.CENTER);
        add(contentWrapper, BorderLayout.CENTER);

        btnDashboard.addActionListener(e -> cardLayout.show(mainContentPanel, "Dashboard"));
        btnThongTin.addActionListener(e -> cardLayout.show(mainContentPanel, "ThongTin"));
        btnTeam.addActionListener(e -> cardLayout.show(mainContentPanel, "Team"));
        btnDauTruong.addActionListener(e -> cardLayout.show(mainContentPanel, "DauTruong"));
        btnCaiDat.addActionListener(e -> cardLayout.show(mainContentPanel, "CaiDat"));

        btnThoat.addActionListener(e -> {
            if (JOptionPane.showConfirmDialog(this, "Đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                this.dispose(); new LoginView().setVisible(true);
            }
        });

        // --- THUẬT TOÁN ĐỒNG HỒ CHỦ NHẬT - SÂN EURO (ĐÃ DỌN SẠCH CHUẨN) ---
        new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            lblTimeNow.setText("TIME: " + now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));

            LocalDateTime nextMatch = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).withHour(19).withMinute(0).withSecond(0);

            if (now.getDayOfWeek() == DayOfWeek.SUNDAY && (now.getHour() > 20 || (now.getHour() == 20 && now.getMinute() >= 30))) {
                nextMatch = nextMatch.plusWeeks(1);
            }

            if (now.getDayOfWeek() == DayOfWeek.SUNDAY && now.getHour() >= 19 && (now.getHour() < 20 || (now.getHour() == 20 && now.getMinute() < 30))) {
                lblCountdown.setText("Sân Euro: Đang đá!");
                lblCountdown.setIcon(taoIcon("images/fire.png", 20, 20)); // Icon lửa
        } else {
                Duration d = Duration.between(now, nextMatch);
                
                // Thuật toán cắt thời gian chuẩn cho Java 8
                long days = d.toDays();
                long hours = d.toHours() % 24;
                long minutes = d.toMinutes() % 60;
                long seconds = d.getSeconds() % 60;
                
                lblCountdown.setText(String.format("Sân Euro: %d ngày %02d:%02d:%02d", days, hours, minutes, seconds));
                lblCountdown.setIcon(taoIcon("images/sandclock.png", 20, 20)); // Icon đồng hồ cát
            }
        }).start(); // Đã xóa số 8 thừa ở cuối
    }

    private void setupMenuButton(JButton btn, JPanel panel) {
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(240, 50));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        panel.add(btn); panel.add(Box.createVerticalStrut(15));
    }

    // --- HÀM PHỤ TRỢ: TẠO ICON CHUẨN ---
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