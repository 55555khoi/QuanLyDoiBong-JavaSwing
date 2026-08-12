package view;

import utils.DBConnect;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginView extends JFrame {

    private GenZTheme.TextFieldChim txtUsername;
    private JPasswordField txtPassword;
    private GenZTheme.ButtonNoiKhoi btnLogin;

    // CardLayout để làm hiệu ứng chuyển cảnh từ Form -> Loading
    private JPanel cardPanel;
    private CardLayout cardLayout;

    public LoginView() {
        setTitle("FC Cột Dọc");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true); // Bỏ viền Windows để trông giống Game/App xịn

        // Bảng nền chính
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 30, 45));
        mainPanel.setBorder(BorderFactory.createLineBorder(GenZTheme.ACCENT_CYAN, 2));

        // --- CỘT TRÁI: LOGO HÌNH ẢNH, TÊN CLB & SLOGAN ---
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setBackground(new Color(20, 25, 35));
        leftPanel.setPreferredSize(new Dimension(350, 500));
        leftPanel.setBorder(new EmptyBorder(40, 20, 40, 20));

        // 1. Thêm hình ảnh Logo đội bóng từ thư mục images/logo.png
        JLabel lblLogoImg = new JLabel();
        lblLogoImg.setAlignmentX(Component.CENTER_ALIGNMENT);
        File logoFile = new File("images/logo.png");
        if (logoFile.exists()) {
            ImageIcon icon = new ImageIcon(logoFile.getAbsolutePath());
            Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
            lblLogoImg.setIcon(new ImageIcon(img));
        } else {
            // Khung dự phòng nếu chưa tìm thấy file ảnh
            lblLogoImg.setPreferredSize(new Dimension(120, 120));
            lblLogoImg.setOpaque(true);
            lblLogoImg.setBackground(new Color(30, 35, 50));
            lblLogoImg.setBorder(BorderFactory.createLineBorder(GenZTheme.ACCENT_CYAN, 1));
        }

        JLabel lblLogo = new JLabel("FC CỘT DỌC", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblLogo.setForeground(GenZTheme.ACCENT_CYAN);
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSlogan = new JLabel("HƠN CẢ MỘT ĐỘI BÓNG", SwingConstants.CENTER);
        lblSlogan.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblSlogan.setForeground(Color.GRAY);
        lblSlogan.setAlignmentX(Component.CENTER_ALIGNMENT);

        leftPanel.add(Box.createVerticalGlue());
        leftPanel.add(lblLogoImg);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        leftPanel.add(lblLogo);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        leftPanel.add(lblSlogan);
        leftPanel.add(Box.createVerticalGlue());

        // --- CỘT PHẢI: FORM ĐĂNG NHẬP & LOADING ---
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);

        // Card 1: Form Đăng nhập
        JPanel loginFormPanel = createLoginForm();
        // Card 2: Màn hình Loading hoạt họa
        JPanel loadingPanel = createLoadingPanel();

        cardPanel.add(loginFormPanel, "LOGIN_FORM");
        cardPanel.add(loadingPanel, "LOADING_SCREEN");

        // Dấu X để tắt App
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topBar.setOpaque(false);
        JLabel lblClose = new JLabel("X");
        lblClose.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblClose.setForeground(Color.GRAY);
        lblClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblClose.setBorder(new EmptyBorder(10, 10, 0, 15));
        lblClose.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                System.exit(0);
            }
        });
        topBar.add(lblClose);

        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setOpaque(false);
        rightContainer.add(topBar, BorderLayout.NORTH);
        rightContainer.add(cardPanel, BorderLayout.CENTER);

        // Lắp ráp
        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(rightContainer, BorderLayout.CENTER);
        add(mainPanel);
    }

    private JPanel createLoginForm() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(50, 60, 50, 60));

        JLabel lblTitle = new JLabel("ĐĂNG NHẬP");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtUsername = new GenZTheme.TextFieldChim("");
        txtUsername.setMaximumSize(new Dimension(300, 45));

        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(300, 45));
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtPassword.setForeground(Color.WHITE);
        txtPassword.setBackground(new Color(20, 25, 35));
        txtPassword.setCaretColor(GenZTheme.ACCENT_CYAN);
        txtPassword.setBorder(txtUsername.getBorder());

        btnLogin = new GenZTheme.ButtonNoiKhoi("VÀO SÂN", null);
        btnLogin.setMaximumSize(new Dimension(300, 45));
        btnLogin.setForeground(GenZTheme.ACCENT_CYAN);
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Sự kiện khi bấm nút Đăng nhập
        btnLogin.addActionListener(e -> xuLyDangNhapAnim());

        form.add(lblTitle);
        form.add(Box.createRigidArea(new Dimension(0, 40)));
        form.add(createLabel("Tên cầu thủ (Tài khoản): Khoi"));
        form.add(Box.createRigidArea(new Dimension(0, 5)));
        form.add(txtUsername);
        form.add(Box.createRigidArea(new Dimension(0, 20)));
        form.add(createLabel("Mật khẩu: 123"));
        form.add(Box.createRigidArea(new Dimension(0, 5)));
        form.add(txtPassword);
        form.add(Box.createRigidArea(new Dimension(0, 40)));
        form.add(btnLogin);

        return form;
    }

    private JPanel createLoadingPanel() {
        JPanel loadingPanel = new JPanel();
        loadingPanel.setLayout(new BoxLayout(loadingPanel, BoxLayout.Y_AXIS));
        loadingPanel.setOpaque(false);
        loadingPanel.setBorder(new EmptyBorder(100, 50, 100, 50));

        JLabel lblWait = new JLabel("ĐANG KẾT NỐI VÀO SÂN...");
        lblWait.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblWait.setForeground(GenZTheme.ACCENT_CYAN);
        lblWait.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Thanh tiến trình hoạt họa (Chạy vô tận)
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true); // Tạo hiệu ứng trượt mượt mà
        progressBar.setMaximumSize(new Dimension(250, 10));
        progressBar.setBackground(new Color(20, 25, 35));
        progressBar.setForeground(GenZTheme.ACCENT_CYAN);
        progressBar.setBorderPainted(false);
        progressBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        loadingPanel.add(Box.createVerticalGlue());
        loadingPanel.add(lblWait);
        loadingPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        loadingPanel.add(progressBar);
        loadingPanel.add(Box.createVerticalGlue());

        return loadingPanel;
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setForeground(Color.LIGHT_GRAY);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    // THUẬT TOÁN XỬ LÝ HOẠT HỌA & ĐĂNG NHẬP
    private void xuLyDangNhapAnim() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa mang giày mà đòi ra sân? Nhập đủ thông tin đi sếp!", "Lỗi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // KÍCH HOẠT HIỆU ỨNG CHUYỂN CẢNH: Ẩn Form -> Hiện Thanh Loading
        cardLayout.show(cardPanel, "LOADING_SCREEN");

        // Sử dụng Timer để giả lập độ trễ tải dữ liệu (1.2 giây)
        Timer timer = new Timer(1200, e -> {
            thucHienDangNhapSQL(user, pass);
        });
        timer.setRepeats(false); // Chỉ chạy 1 lần
        timer.start();
    }

    private void thucHienDangNhapSQL(String user, String pass) {
        try (Connection conn = DBConnect.getConnection()) {

            // 1. Kiểm tra tài khoản trong bảng TaiKhoan (Khớp với cột Username và Password trong SQL của Khôi)
            String sqlTK = "SELECT Role FROM TaiKhoan WHERE Username = ? AND Password = ?";
            PreparedStatement psTK = conn.prepareStatement(sqlTK);
            psTK.setString(1, user);
            psTK.setString(2, pass);
            ResultSet rsTK = psTK.executeQuery();

            if (rsTK.next()) {
                int role = rsTK.getInt("Role");

                // 2. TẠO CÂU LỆNH SQL ĐỂ LẤY THÔNG TIN TỪ BẢNG CẦU THỦ
                String sqlCT = "SELECT TenCauThu, ViTri, OVR, AvatarPath FROM CauThu WHERE TenCauThu COLLATE Latin1_General_CI_AI = ?";
                PreparedStatement psCT = conn.prepareStatement(sqlCT);
                psCT.setString(1, user);
                ResultSet rsCT = psCT.executeQuery();

                String tenChuan = user;
                String viTri = "Cầu thủ";
                double ovr = 6.0;
                String avatar = "";

                if (rsCT.next()) {
                    tenChuan = rsCT.getString("TenCauThu");
                    viTri = rsCT.getString("ViTri");
                    ovr = rsCT.getDouble("OVR");
                    avatar = rsCT.getString("AvatarPath");
                }

                // 3. Đăng nhập thành công -> Mở giao diện chính và đóng form này lại
                new MainSystemView(user, role, tenChuan, viTri, ovr, avatar).setVisible(true);
                this.dispose();
            } else {
                // Sai pass -> Trả lại màn hình form nhập liệu
                cardLayout.show(cardPanel, "LOGIN_FORM");
                JOptionPane.showMessageDialog(this, "Tên hoặc Mật khẩu không đúng! Kiểm tra lại nhé.", "Sai thông tin", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            cardLayout.show(cardPanel, "LOGIN_FORM");
            JOptionPane.showMessageDialog(this, "Lỗi kết nối cơ sở dữ liệu!", "Báo động", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {}

        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}