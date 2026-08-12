package view;

import utils.DBConnect;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class XepTeamView extends JPanel {

    private JPanel pnlTeam1, pnlTeam2, pnlTeam3, columnsPanel;
    private JPanel colTeam1, colTeam2, colTeam3;
    private GenZTheme.ButtonNoiKhoi btnXepAuto, btnCapNhat, btnThemNhanh, btnChupAnh;
    private JComboBox<String> cbSoDoi;
    private int userRole;

    public XepTeamView(int role) {
        this.userRole = role;
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // --- KHU VỰC CỘT TEAM ---
        columnsPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        columnsPanel.setOpaque(false);

        pnlTeam1 = createTeamListPanel();
        pnlTeam2 = createTeamListPanel();
        pnlTeam3 = createTeamListPanel();

        colTeam1 = createTeamColumn("TEAM 1", new Color(255, 71, 87), pnlTeam1);
        colTeam2 = createTeamColumn("TEAM 2", GenZTheme.ACCENT_CYAN, pnlTeam2);
        colTeam3 = createTeamColumn("TEAM 3", new Color(254, 202, 87), pnlTeam3);

        columnsPanel.add(colTeam1);
        columnsPanel.add(colTeam2);
        columnsPanel.add(colTeam3);

        // --- TOP PANEL ---
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);
        topPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JLabel lblTitle = new JLabel("TEAM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(GenZTheme.ACCENT_CYAN);
        topPanel.add(lblTitle, BorderLayout.WEST);

        // --- THANH CÔNG CỤ (ACTION PANEL) ---
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        cbSoDoi = new JComboBox<>(new String[]{"Chia 2 Team", "Chia 3 Team"});
        cbSoDoi.setPreferredSize(new Dimension(115, 35));
        cbSoDoi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cbSoDoi.setUI(new javax.swing.plaf.basic.BasicComboBoxUI());
        cbSoDoi.setBackground(new Color(25, 30, 45));
        cbSoDoi.setForeground(Color.WHITE);
        cbSoDoi.setFocusable(false);
        cbSoDoi.setBorder(BorderFactory.createLineBorder(GenZTheme.ACCENT_CYAN, 1));
        cbSoDoi.addActionListener(e -> capNhatGiaoDienCot());

        btnCapNhat = new GenZTheme.ButtonNoiKhoi("CẬP NHẬT", null);
        btnCapNhat.setForeground(GenZTheme.TEXT_WHITE);
        btnCapNhat.setPreferredSize(new Dimension(95, 35));
        btnCapNhat.addActionListener(e -> taiDoiHinhTuServer());

        btnChupAnh = new GenZTheme.ButtonNoiKhoi("CHỤP ẢNH", null);
        btnChupAnh.setForeground(new Color(253, 121, 168));
        btnChupAnh.setPreferredSize(new Dimension(200, 35));
        btnChupAnh.addActionListener(e -> xuatAnhDoiHinhExcel());

        btnThemNhanh = new GenZTheme.ButtonNoiKhoi("THÊM KHÁCH", null);
        btnThemNhanh.setForeground(new Color(255, 159, 67));
        btnThemNhanh.setPreferredSize(new Dimension(200, 35));
        btnThemNhanh.addActionListener(e -> hienDialogThemKhachMoi());

        btnXepAuto = new GenZTheme.ButtonNoiKhoi("XẾP AUTO", null);
        btnXepAuto.setForeground(GenZTheme.ACCENT_CYAN);
        btnXepAuto.setPreferredSize(new Dimension(200, 35));

        // --- THUẬT TOÁN CHIA CÂN BẰNG TỔNG OVR TUYỆT ĐỐI ---
        btnXepAuto.addActionListener(e -> {
            pnlTeam1.removeAll(); pnlTeam2.removeAll(); pnlTeam3.removeAll();
            capNhatGiaoDienCot();

            class PlayerTemp {
                String ten, avatar; double ovr;
                PlayerTemp(String t, double o, String a) { ten=t; ovr=o; avatar=a; }
            }
            List<PlayerTemp> danhSach = new ArrayList<>();

            try (Connection conn = DBConnect.getConnection()) {
                String sql = "SELECT c.TenCauThu, c.OVR, c.AvatarPath " +
                        "FROM CauThu c " +
                        "JOIN LichSuDiemDanh l ON c.TenCauThu = l.TenCauThu " +
                        "WHERE l.TrangThai = N'Tham gia' " +
                        "AND l.NgayDa = (SELECT TOP 1 NgayDa FROM LichSuDiemDanh ORDER BY NgayDa DESC) " +
                        "ORDER BY c.OVR DESC";
                try (PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        String avatar = rs.getString("AvatarPath");
                        danhSach.add(new PlayerTemp(rs.getString("TenCauThu"), rs.getDouble("OVR"), avatar == null ? "" : avatar));
                    }
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Lỗi truy xuất điểm danh! Hãy kiểm tra tab Thông tin.", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (danhSach.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Chưa có ai điểm danh tham gia tuần này cả!", "Báo động", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int soDoi = cbSoDoi.getSelectedIndex() == 0 ? 2 : 3;

            List<PlayerTemp> danhSachRandom = new ArrayList<>();
            for (int i = 0; i < danhSach.size(); i += soDoi) {
                int endIndex = Math.min(i + soDoi, danhSach.size());
                List<PlayerTemp> nhom = new ArrayList<>(danhSach.subList(i, endIndex));
                java.util.Collections.shuffle(nhom);
                danhSachRandom.addAll(nhom);
            }

            List<PlayerTemp> team1 = new ArrayList<>();
            List<PlayerTemp> team2 = new ArrayList<>();
            List<PlayerTemp> team3 = new ArrayList<>();

            for (int i = 0; i < danhSachRandom.size(); i++) {
                PlayerTemp p = danhSachRandom.get(i);
                int vong = i / soDoi;
                int viTriTrongVong = i % soDoi;
                int teamId;

                if (soDoi == 2) {
                    if (vong % 2 == 0) teamId = viTriTrongVong;
                    else teamId = 1 - viTriTrongVong;

                    if (teamId == 0) team1.add(p);
                    else team2.add(p);
                } else {
                    if (vong % 2 == 0) teamId = viTriTrongVong;
                    else teamId = soDoi - 1 - viTriTrongVong;

                    if (teamId == 0) team1.add(p);
                    else if (teamId == 1) team2.add(p);
                    else team3.add(p);
                }
            }

            for (PlayerTemp p : team1) themCauThuVaoTeam(pnlTeam1, p.ten, p.ovr, p.avatar);
            for (PlayerTemp p : team2) themCauThuVaoTeam(pnlTeam2, p.ten, p.ovr, p.avatar);
            if (soDoi == 3) {
                for (PlayerTemp p : team3) themCauThuVaoTeam(pnlTeam3, p.ten, p.ovr, p.avatar);
            }

            pnlTeam1.revalidate(); pnlTeam1.repaint();
            pnlTeam2.revalidate(); pnlTeam2.repaint();
            pnlTeam3.revalidate(); pnlTeam3.repaint();

            luuNgamDoiHinh();
        });

        if (role < 2) {
            actionPanel.add(btnCapNhat);
            actionPanel.add(btnChupAnh);
        } else {
            actionPanel.add(cbSoDoi);
            actionPanel.add(btnChupAnh);
            actionPanel.add(btnThemNhanh);
            actionPanel.add(btnXepAuto);
        }

        topPanel.add(actionPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(columnsPanel, BorderLayout.CENTER);

        taiDoiHinhTuServer();
    }

    private void capNhatGiaoDienCot() {
        columnsPanel.removeAll();
        if (cbSoDoi.getSelectedIndex() == 0) {
            columnsPanel.setLayout(new GridLayout(1, 2, 15, 0));
            columnsPanel.add(colTeam1);
            columnsPanel.add(colTeam2);
        } else {
            columnsPanel.setLayout(new GridLayout(1, 3, 15, 0));
            columnsPanel.add(colTeam1);
            columnsPanel.add(colTeam2);
            columnsPanel.add(colTeam3);
        }
        columnsPanel.revalidate();
        columnsPanel.repaint();
    }

    private String getTierString(double ovr) {
        if (ovr >= 9.5) return "Rank S";
        if (ovr >= 8.5) return "Rank A+";
        if (ovr >= 7.5) return "Rank A";
        if (ovr >= 6.5) return "Rank A-";
        return "Rank B";
    }

    private void hienDialogThemKhachMoi() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Thêm thành viên/khách", true);
        dialog.setSize(380, 260);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(25, 30, 45));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GenZTheme.ACCENT_CYAN, 2),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        JLabel lblTitle = new JLabel("THÊM THÀNH VIÊN / KHÁCH MỜI");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(GenZTheme.ACCENT_CYAN);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lbl1 = new JLabel("Tên khách mời:");
        lbl1.setForeground(Color.WHITE);
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtTenKhach = new JTextField();
        txtTenKhach.setMaximumSize(new Dimension(340, 35));
        txtTenKhach.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtTenKhach.setBackground(new Color(35, 40, 55));
        txtTenKhach.setForeground(Color.WHITE);
        txtTenKhach.setCaretColor(GenZTheme.ACCENT_CYAN);
        txtTenKhach.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 90)));

        JLabel lbl2 = new JLabel("Hạng năng lực:");
        lbl2.setForeground(Color.WHITE);
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComboBox<String> cbTier = new JComboBox<>(new String[]{"Rank S", "Rank A+", "Rank A", "Rank A-", "Rank B"});
        cbTier.setMaximumSize(new Dimension(340, 35));
        cbTier.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cbTier.setUI(new javax.swing.plaf.basic.BasicComboBoxUI());
        cbTier.setBackground(new Color(35, 40, 55));
        cbTier.setForeground(Color.WHITE);
        cbTier.setFocusable(false);
        cbTier.setBorder(BorderFactory.createLineBorder(new Color(60, 70, 90)));
        cbTier.setSelectedIndex(2);

        contentPanel.add(lblTitle);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(lbl1);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(txtTenKhach);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(lbl2);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(cbTier);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);

        GenZTheme.ButtonNoiKhoi btnCancel = new GenZTheme.ButtonNoiKhoi("HỦY", null);
        btnCancel.setForeground(new Color(255, 71, 87));
        btnCancel.setPreferredSize(new Dimension(100, 35));

        GenZTheme.ButtonNoiKhoi btnOk = new GenZTheme.ButtonNoiKhoi("XÁC NHẬN", null);
        btnOk.setForeground(new Color(46, 213, 115));
        btnOk.setPreferredSize(new Dimension(200, 35));

        final boolean[] isConfirmed = {false};

        btnOk.addActionListener(e -> {
            isConfirmed[0] = true;
            dialog.dispose();
        });

        btnCancel.addActionListener(e -> dialog.dispose());

        btnPanel.add(btnCancel);
        btnPanel.add(btnOk);

        panel.add(contentPanel, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);

        if (isConfirmed[0]) {
            String ten = txtTenKhach.getText().trim();
            if (ten.isEmpty()) return;

            double ovr = 7.5;
            int sel = cbTier.getSelectedIndex();
            if (sel == 0) ovr = 9.5;
            else if (sel == 1) ovr = 8.5;
            else if (sel == 2) ovr = 7.5;
            else if (sel == 3) ovr = 6.5;
            else ovr = 5.5;

            String tenDayDu = ten + " (Khách)";

            try (Connection conn = DBConnect.getConnection()) {
                String sqlCheck = "SELECT COUNT(*) FROM CauThu WHERE TenCauThu = ?";
                try (PreparedStatement psCheck = conn.prepareStatement(sqlCheck)) {
                    psCheck.setString(1, tenDayDu);
                    ResultSet rs = psCheck.executeQuery();
                    if (rs.next() && rs.getInt(1) == 0) {
                        String sqlInsertCauThu = "INSERT INTO CauThu (TenCauThu, ViTri, OVR) VALUES (?, N'Khách', ?)";
                        try (PreparedStatement psIns = conn.prepareStatement(sqlInsertCauThu)) {
                            psIns.setString(1, tenDayDu);
                            psIns.setDouble(2, ovr);
                            psIns.executeUpdate();
                        }
                    }
                }

                String sqlGetDate = "SELECT TOP 1 NgayDa FROM LichSuDiemDanh ORDER BY NgayDa DESC";
                String ngayDaMoiNhat = null;
                try (PreparedStatement psDate = conn.prepareStatement(sqlGetDate);
                     ResultSet rsDate = psDate.executeQuery()) {
                    if (rsDate.next()) {
                        ngayDaMoiNhat = rsDate.getString("NgayDa");
                    }
                }

                if (ngayDaMoiNhat != null) {
                    String sqlCheckDD = "SELECT COUNT(*) FROM LichSuDiemDanh WHERE NgayDa = ? AND TenCauThu = ?";
                    try (PreparedStatement psCC = conn.prepareStatement(sqlCheckDD)) {
                        psCC.setString(1, ngayDaMoiNhat);
                        psCC.setString(2, tenDayDu);
                        ResultSet rsCC = psCC.executeQuery();
                        if (rsCC.next() && rsCC.getInt(1) == 0) {
                            String sqlInsDD = "INSERT INTO LichSuDiemDanh (NgayDa, TenCauThu, TrangThai) VALUES (?, ?, N'Tham gia')";
                            try (PreparedStatement psIDD = conn.prepareStatement(sqlInsDD)) {
                                psIDD.setString(1, ngayDaMoiNhat);
                                psIDD.setString(2, tenDayDu);
                                psIDD.executeUpdate();
                            }
                        }
                    }
                }

                JOptionPane.showMessageDialog(this, "Đã thêm khách thành công!");
                btnXepAuto.doClick();

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi khi thêm khách: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void luuNgamDoiHinh() {
        if (userRole < 2) return;
        try (Connection conn = DBConnect.getConnection()) {
            try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM DoiHinhDaDuyet")) { psDel.executeUpdate(); }
            luuDanhSachTeamVaoDB(conn, pnlTeam1, "Team1");
            luuDanhSachTeamVaoDB(conn, pnlTeam2, "Team2");
            if (cbSoDoi.getSelectedIndex() == 1) {
                luuDanhSachTeamVaoDB(conn, pnlTeam3, "Team3");
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void luuDanhSachTeamVaoDB(Connection conn, JPanel pnlTeam, String tenTeam) throws Exception {
        String sqlInsert = "INSERT INTO DoiHinhDaDuyet (TenTeam, TenCauThu, OVR, AvatarPath) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
            for (Component comp : pnlTeam.getComponents()) {
                if (comp instanceof JPanel) {
                    JPanel pnlPlayer = (JPanel) comp;
                    String ten = (String) pnlPlayer.getClientProperty("playerName");
                    Double ovr = (Double) pnlPlayer.getClientProperty("playerOvr");
                    String avatar = (String) pnlPlayer.getClientProperty("avatarPath");
                    if (ten != null) {
                        ps.setString(1, tenTeam); ps.setString(2, ten);
                        ps.setDouble(3, ovr != null ? ovr : 6.0); ps.setString(4, avatar != null ? avatar : "");
                        ps.executeUpdate();
                    }
                }
            }
        }
    }

    private void taiDoiHinhTuServer() {
        pnlTeam1.removeAll(); pnlTeam2.removeAll(); pnlTeam3.removeAll();
        boolean hasTeam3 = false;
        try (Connection conn = DBConnect.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM DoiHinhDaDuyet");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String tenTeam = rs.getString("TenTeam"), tenCauThu = rs.getString("TenCauThu"), avatar = rs.getString("AvatarPath");
                double ovr = rs.getDouble("OVR");
                if (avatar == null) avatar = "";
                if ("Team1".equalsIgnoreCase(tenTeam)) themCauThuVaoTeam(pnlTeam1, tenCauThu, ovr, avatar);
                else if ("Team2".equalsIgnoreCase(tenTeam)) themCauThuVaoTeam(pnlTeam2, tenCauThu, ovr, avatar);
                else if ("Team3".equalsIgnoreCase(tenTeam)) {
                    themCauThuVaoTeam(pnlTeam3, tenCauThu, ovr, avatar);
                    hasTeam3 = true;
                }
            }
            cbSoDoi.setSelectedIndex(hasTeam3 ? 1 : 0);
            capNhatGiaoDienCot();

            pnlTeam1.revalidate(); pnlTeam1.repaint();
            pnlTeam2.revalidate(); pnlTeam2.repaint();
            pnlTeam3.revalidate(); pnlTeam3.repaint();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private JPanel createTeamListPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(GenZTheme.SHADOW_DARK);
        if (userRole >= 2) {
            panel.setTransferHandler(new TransferHandler() {
                @Override public boolean canImport(TransferSupport support) { return support.isDataFlavorSupported(DataFlavor.stringFlavor); }
                @Override public boolean importData(TransferSupport support) {
                    try {
                        String[] parts = ((String) support.getTransferable().getTransferData(DataFlavor.stringFlavor)).split("\\|");
                        JPanel targetPanel = (JPanel) support.getComponent();
                        themCauThuVaoTeam(targetPanel, parts[0], Double.parseDouble(parts[1]), "");
                        targetPanel.revalidate(); targetPanel.repaint();
                        luuNgamDoiHinh();
                        return true;
                    } catch (Exception e) { return false; }
                }
            });
        }
        return panel;
    }

    private JPanel createTeamColumn(String title, Color neonColor, JPanel teamListPanel) {
        GenZTheme.PanelNoiKhoi panel = new GenZTheme.PanelNoiKhoi(20);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel lblHeader = new JLabel(title, SwingConstants.CENTER);
        lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblHeader.setForeground(neonColor);
        lblHeader.setBorder(new EmptyBorder(0, 0, 10, 0));
        panel.add(lblHeader, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(teamListPanel);
        scroll.setBorder(BorderFactory.createLineBorder(GenZTheme.SHADOW_DARK, 2));
        scroll.getViewport().setBackground(GenZTheme.SHADOW_DARK);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    public void themCauThuVaoTeam(JPanel pnlTeam, String ten, double ovr, String avatarPath) {
        JPanel pnlPlayer = new JPanel(new BorderLayout(8, 0));
        pnlPlayer.setOpaque(false);
        pnlPlayer.setMaximumSize(new Dimension(500, 45));
        pnlPlayer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, GenZTheme.SHADOW_LIGHT), new EmptyBorder(4, 4, 4, 4)));
        pnlPlayer.putClientProperty("playerName", ten); pnlPlayer.putClientProperty("playerOvr", ovr); pnlPlayer.putClientProperty("avatarPath", avatarPath);

        JLabel lblAvatar = new JLabel();
        lblAvatar.setPreferredSize(new Dimension(35, 35));
        if (avatarPath != null && !avatarPath.isEmpty() && new File(avatarPath).exists()) {
            lblAvatar.setIcon(new ImageIcon(new ImageIcon(avatarPath).getImage().getScaledInstance(35, 35, Image.SCALE_SMOOTH)));
        } else {
            lblAvatar.setOpaque(true); lblAvatar.setBackground(GenZTheme.BG_COLOR); lblAvatar.setBorder(BorderFactory.createLineBorder(GenZTheme.ACCENT_CYAN, 1));
        }

        pnlPlayer.add(lblAvatar, BorderLayout.WEST);

        String rankColor = "white";
        if (ovr >= 9.5) rankColor = "#ff4757";
        else if (ovr >= 8.5) rankColor = "#ffa502";
        else if (ovr >= 7.5) rankColor = "#2ed573";
        else if (ovr >= 6.5) rankColor = "#7bed9f";
        else rankColor = "#dfe4ea";

        pnlPlayer.add(new JLabel("<html><b style='color:white; font-size:11px;'>" + ten + "</b><br><span style='color:" + rankColor + "; font-size:10px; font-weight:bold;'>" + getTierString(ovr) + "</span></html>"), BorderLayout.CENTER);

        if (userRole >= 2) {
            JButton btnXoa = new JButton("X");
            btnXoa.setBackground(new Color(231, 76, 60)); btnXoa.setForeground(Color.WHITE); btnXoa.setFont(new Font("Segoe UI", Font.BOLD, 11));
            btnXoa.setFocusPainted(false); btnXoa.setBorderPainted(false); btnXoa.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // --- ĐÃ NÂNG CẤP: KHI BẤM NÚT XÓA [X], CẬP NHẬT TRẠNG THÁI NGHỈ TRONG DATABASE ---
            btnXoa.addActionListener(e -> {
                Container p = pnlPlayer.getParent();
                if (p != null) {
                    p.remove(pnlPlayer);
                    p.revalidate();
                    p.repaint();

                    // Cập nhật trạng thái điểm danh của cầu thủ này thành "Nghỉ" trong SQL
                    try (Connection conn = DBConnect.getConnection()) {
                        String sqlUpd = "UPDATE LichSuDiemDanh SET TrangThai = N'Nghỉ' WHERE TenCauThu = ? AND NgayDa = (SELECT TOP 1 NgayDa FROM LichSuDiemDanh ORDER BY NgayDa DESC)";
                        try (PreparedStatement ps = conn.prepareStatement(sqlUpd)) {
                            ps.setString(1, ten);
                            ps.executeUpdate();
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }

                    luuNgamDoiHinh();
                }
            });
            pnlPlayer.add(btnXoa, BorderLayout.EAST);

            pnlPlayer.setTransferHandler(new TransferHandler("text") {
                @Override protected Transferable createTransferable(JComponent c) { return new StringSelection(ten + "|" + ovr); }
                @Override public int getSourceActions(JComponent c) { return MOVE; }
                @Override protected void exportDone(JComponent source, Transferable data, int action) {
                    if (action == MOVE) {
                        Container p = source.getParent();
                        if (p != null) { p.remove(source); p.revalidate(); p.repaint(); luuNgamDoiHinh(); }
                    }
                }
            });
            pnlPlayer.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mousePressed(java.awt.event.MouseEvent e) { ((JComponent)e.getSource()).getTransferHandler().exportAsDrag((JComponent)e.getSource(), e, TransferHandler.MOVE); }
            });
        }
        pnlTeam.add(pnlPlayer);
    }

    private List<String> layDanhSachTen(JPanel pnlTeam) {
        List<String> dsTen = new ArrayList<>();
        for (Component comp : pnlTeam.getComponents()) {
            if (comp instanceof JPanel) {
                String ten = (String) ((JPanel) comp).getClientProperty("playerName");
                if (ten != null) {
                    if(ten.contains(" (")) {
                        ten = ten.substring(0, ten.indexOf(" ("));
                    }
                    dsTen.add(ten);
                }
            }
        }
        return dsTen;
    }

    private void xuatAnhDoiHinhExcel() {
        try {
            boolean is3Teams = cbSoDoi.getSelectedIndex() == 1;

            List<String> t1 = layDanhSachTen(pnlTeam1);
            List<String> t2 = layDanhSachTen(pnlTeam2);
            List<String> t3 = is3Teams ? layDanhSachTen(pnlTeam3) : new ArrayList<>();

            int colWidth = 350;
            int rowHeight = 70;
            int headerHeight = 100;
            int maxRows = Math.max(t1.size(), Math.max(t2.size(), t3.size()));

            int colsCount = is3Teams ? 3 : 2;
            int width = colWidth * colsCount;
            int height = headerHeight + (maxRows * rowHeight) + 20;

            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2d.setColor(new Color(255, 30, 30)); g2d.fillRect(0, 0, colWidth, height);
            g2d.setColor(new Color(0, 191, 255)); g2d.fillRect(colWidth, 0, colWidth, height);

            if (is3Teams) {
                g2d.setColor(new Color(255, 242, 0)); g2d.fillRect(colWidth * 2, 0, colWidth, height);
            }

            g2d.setColor(Color.BLACK);
            Font headerFont = new Font("Times New Roman", Font.BOLD, 55);
            g2d.setFont(headerFont);
            g2d.drawString("Team 1", 20, 75);
            g2d.drawString("Team 2", colWidth + 20, 75);
            if (is3Teams) {
                g2d.drawString("Team 3", colWidth * 2 + 20, 75);
            }

            Font nameFont = new Font("Times New Roman", Font.PLAIN, 50);
            g2d.setFont(nameFont);
            for (int i = 0; i < t1.size(); i++) g2d.drawString(t1.get(i), 20, headerHeight + (i * rowHeight) + 50);
            for (int i = 0; i < t2.size(); i++) g2d.drawString(t2.get(i), colWidth + 20, headerHeight + (i * rowHeight) + 50);
            if (is3Teams) {
                for (int i = 0; i < t3.size(); i++) g2d.drawString(t3.get(i), colWidth * 2 + 20, headerHeight + (i * rowHeight) + 50);
            }

            g2d.dispose();

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Lưu ảnh Đội Hình gửi Zalo");
            fileChooser.setSelectedFile(new File("DoiHinh_Zalo.png"));
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                if (!fileToSave.getAbsolutePath().toLowerCase().endsWith(".png")) {
                    fileToSave = new File(fileToSave.getAbsolutePath() + ".png");
                }
                javax.imageio.ImageIO.write(image, "png", fileToSave);
                JOptionPane.showMessageDialog(this, "Đã tạo ảnh gửi Zalo thành công tại:\n" + fileToSave.getAbsolutePath(), "Thành công", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi xuất ảnh: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }
}