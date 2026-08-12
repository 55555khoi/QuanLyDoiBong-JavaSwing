package view;

import utils.DBConnect;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CaiDatView extends JPanel {
    private GenZTheme.TextFieldChim txtTenDangNhap, txtTen;
    private JComboBox<String> cbRank;
    private JPasswordField txtMatKhau;

    private String tenDangNhapGoc;
    private String tenCauThuGoc;
    private int userRole;

    public CaiDatView(String tenDangNhapHienTai, String tenHienTai, int role) {
        this.tenDangNhapGoc = tenDangNhapHienTai;
        this.tenCauThuGoc = tenHienTai;
        this.userRole = role;

        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("CÀI ĐẶT CÁ NHÂN & CHỈ SỐ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(GenZTheme.ACCENT_CYAN);
        lblTitle.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(lblTitle, BorderLayout.NORTH);

        GenZTheme.PanelNoiKhoi formContainer = new GenZTheme.PanelNoiKhoi(25);
        formContainer.setLayout(new BorderLayout());
        formContainer.setBorder(new EmptyBorder(15, 40, 15, 40));

        JPanel formGrid = new JPanel(new GridLayout(4, 2, 15, 15));
        formGrid.setOpaque(false);

        txtTenDangNhap = new GenZTheme.TextFieldChim(tenDangNhapHienTai);

        // --- KHÓA CHẶT TÊN HIỂN THỊ (TÊN GỐC) ---
        txtTen = new GenZTheme.TextFieldChim(tenHienTai);
        txtTen.setEditable(false);
        txtTen.setForeground(Color.GRAY);
        txtTen.setToolTipText("Tên gốc đã bị khóa. Chỉ có Admin mới được sửa trong SQL Server.");

        String[] ranks = {"Rank S", "Rank A+", "Rank A", "Rank A-", "Rank B"};
        // (Giả sử biến của em tên là cbRank)
        // 1. BẮT BUỘC PHẢI KHỞI TẠO TRƯỚC (Dòng này phải nằm trên cùng)
        cbRank = new JComboBox<>(new String[]{"Rank S", "Rank A+", "Rank A", "Rank A-", "Rank B"});

        // 2. SAU ĐÓ MỚI ĐẾN ĐOẠN CODE "LỘT XÁC" (Tô màu)
        cbRank.setBackground(new Color(20, 25, 35));
        cbRank.setForeground(Color.WHITE);
        cbRank.setFont(new Font("Segoe UI", Font.BOLD, 14));
        cbRank.setFocusable(false);
        cbRank.setBorder(BorderFactory.createLineBorder(new Color(0, 200, 255), 1));

        cbRank.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setBorder(new javax.swing.border.EmptyBorder(8, 10, 8, 10));
                if (isSelected) {
                    label.setBackground(new Color(0, 200, 255));
                    label.setForeground(Color.BLACK);
                } else {
                    label.setBackground(new Color(20, 25, 35));
                    label.setForeground(Color.WHITE);
                }
                return label;
            }
        });

        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT OVR FROM CauThu WHERE TenCauThu = ?")) {
            ps.setString(1, tenHienTai);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double ovr = rs.getDouble("OVR");
                    if (ovr >= 9.5) cbRank.setSelectedIndex(0);
                    else if (ovr >= 8.5) cbRank.setSelectedIndex(1);
                    else if (ovr >= 7.5) cbRank.setSelectedIndex(2);
                    else if (ovr >= 6.5) cbRank.setSelectedIndex(3);
                    else cbRank.setSelectedIndex(4);
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }

        txtMatKhau = new JPasswordField();
        txtMatKhau.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtMatKhau.setForeground(GenZTheme.TEXT_WHITE);
        txtMatKhau.setBackground(new Color(20, 25, 35));
        txtMatKhau.setCaretColor(GenZTheme.ACCENT_CYAN);
        txtMatKhau.setBorder(txtTenDangNhap.getBorder());

        formGrid.add(createLabel("Tên đăng nhập:"));
        formGrid.add(txtTenDangNhap);
        formGrid.add(createLabel("Tên hiển thị (Khóa):"));
        formGrid.add(txtTen);
        formGrid.add(createLabel("HRank:"));
        formGrid.add(cbRank);
        formGrid.add(createLabel("Mật khẩu mới:"));
        formGrid.add(txtMatKhau);

        formContainer.add(formGrid, BorderLayout.CENTER);

        JPanel bottomArea = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomArea.setOpaque(false);
        bottomArea.setBorder(new EmptyBorder(25, 0, 0, 0));

        GenZTheme.ButtonNoiKhoi btnLuu = new GenZTheme.ButtonNoiKhoi("LƯU THAY ĐỔI", null);
        btnLuu.setPreferredSize(new Dimension(200, 45));
        btnLuu.setForeground(GenZTheme.ACCENT_CYAN);
        btnLuu.addActionListener(e -> luuCaiDat());

        bottomArea.add(btnLuu);
        formContainer.add(bottomArea, BorderLayout.SOUTH);
        add(formContainer, BorderLayout.CENTER);

        if (role < 2) {
            cbRank.setEnabled(false);
            cbRank.setToolTipText("Chỉ Đội trưởng mới có quyền thay đổi Hạng");
        }
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(GenZTheme.TEXT_WHITE);
        return lbl;
    }

    private void luuCaiDat() {
        String tenDangNhapMoi = txtTenDangNhap.getText().trim();
        String matKhauMoi = new String(txtMatKhau.getPassword()).trim();

        if (tenDangNhapMoi.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tên đăng nhập không được để trống!", "Cảnh báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double ovrMoi = 6.0;
        int idx = cbRank.getSelectedIndex();
        if (idx == 0) ovrMoi = 10.0;
        else if (idx == 1) ovrMoi = 9.0;
        else if (idx == 2) ovrMoi = 8.0;
        else if (idx == 3) ovrMoi = 7.0;

        try (Connection conn = DBConnect.getConnection()) {

            // 1. Cập nhật Tên Đăng Nhập & Mật Khẩu
            String sqlTK = "UPDATE TaiKhoan SET Username = ?";
            if (!matKhauMoi.isEmpty()) sqlTK += ", Password = ?";
            sqlTK += " WHERE Username = ?";

            try (PreparedStatement psTK = conn.prepareStatement(sqlTK)) {
                psTK.setString(1, tenDangNhapMoi);
                if (!matKhauMoi.isEmpty()) {
                    psTK.setString(2, matKhauMoi);
                    psTK.setString(3, tenDangNhapGoc);
                } else {
                    psTK.setString(2, tenDangNhapGoc);
                }
                psTK.executeUpdate();
            }

            // 2. Cập nhật Rank (Tên hiển thị bị bỏ qua, không update)
            String sqlCT = "UPDATE CauThu SET OVR = ? WHERE TenCauThu = ?";
            try (PreparedStatement psCT = conn.prepareStatement(sqlCT)) {
                psCT.setDouble(1, ovrMoi);
                psCT.setString(2, tenCauThuGoc); // Dùng tên gốc tìm kiếm
                psCT.executeUpdate();
            }

            tenDangNhapGoc = tenDangNhapMoi;
            JOptionPane.showMessageDialog(this, "Cập nhật thành công!\nXin vui lòng Đăng Xuất và Đăng Nhập lại để xem thông tin mới.", "Thành công", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Không thể lưu! Chi tiết lỗi:\n" + ex.getMessage(), "Lỗi Cơ Sở Dữ Liệu", JOptionPane.ERROR_MESSAGE);
        }
    }
}