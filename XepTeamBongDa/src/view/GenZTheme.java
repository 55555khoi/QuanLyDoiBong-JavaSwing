package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GenZTheme {

    // ==========================================
    // BẢNG MÀU GEN Z - DARK MODE & NEON CYAN
    // ==========================================
    public static final Color BG_COLOR = new Color(26, 32, 44);       // Xanh Navy Đen (Gunmetal)
    public static final Color SHADOW_DARK = new Color(15, 20, 28);    // Bóng đổ sâu cực tối
    public static final Color SHADOW_LIGHT = new Color(40, 48, 65);   // Ánh sáng hắt viền
    public static final Color ACCENT_CYAN = new Color(0, 210, 255);   // Xanh dương Dạ quang (Điểm nhấn)
    public static final Color TEXT_WHITE = new Color(226, 232, 240);  // Trắng xám chống mỏi mắt

    // 1. CHUẨN MỰC PANEL NỔI KHỐI (NEUMORPHISM)
    public static class PanelNoiKhoi extends JPanel {
        private int radius;
        public PanelNoiKhoi(int radius) {
            this.radius = radius;
            setOpaque(false);
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(SHADOW_DARK);
            g2.fillRoundRect(3, 3, getWidth() - 3, getHeight() - 3, radius, radius);

            g2.setColor(SHADOW_LIGHT);
            g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, radius, radius);

            g2.setColor(BG_COLOR);
            g2.fillRoundRect(1, 1, getWidth() - 4, getHeight() - 4, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 2. CHUẨN MỰC NÚT BẤM MENU
    public static class ButtonNoiKhoi extends JButton {
        public ButtonNoiKhoi(String text, String iconPath) {
            super(text);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(TEXT_WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (iconPath != null) {
                try {
                    Image img = new ImageIcon(iconPath).getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                    setIcon(new ImageIcon(img));
                    setIconTextGap(15);
                } catch (Exception e) {}
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (getModel().isPressed()) {
                g2.setColor(SHADOW_DARK);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(BG_COLOR);
                g2.fillRoundRect(2, 2, getWidth()-4, getHeight()-4, 15, 15);
            } else {
                g2.setColor(SHADOW_DARK);
                g2.fillRoundRect(2, 2, getWidth()-2, getHeight()-2, 15, 15);
                g2.setColor(SHADOW_LIGHT);
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 15, 15);
                g2.setColor(getModel().isRollover() ? new Color(35, 42, 55) : BG_COLOR);
                g2.fillRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // 3. CHUẨN MỰC Ô NHẬP LIỆU CHÌM (DEBOSSED)
    public static class TextFieldChim extends JTextField {
        public TextFieldChim(String text) {
            super(text);
            setFont(new Font("Segoe UI", Font.PLAIN, 16));
            setForeground(TEXT_WHITE);
            setBackground(new Color(20, 25, 35)); // Màu nền tối hơn lõm xuống
            setCaretColor(ACCENT_CYAN); // Con trỏ chuột nháy màu Xanh Neon
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createBevelBorder(javax.swing.border.BevelBorder.LOWERED,
                            SHADOW_DARK, SHADOW_DARK, SHADOW_LIGHT, SHADOW_LIGHT),
                    new EmptyBorder(10, 15, 10, 15)
            ));
        }
    }
}