import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class AdminPanel extends JFrame {

    // ── Palette (mirrors Dashboard) ──────────────────────────────────────────
    private static final Color BG_DARK      = new Color(13,  27,  57);
    private static final Color CARD_BG      = new Color(20,  40,  80);
    private static final Color CARD_BORDER  = new Color(40,  65, 110);
    private static final Color ACCENT_BLUE  = new Color(59, 130, 246);
    private static final Color ACCENT_RED   = new Color(239,  68,  68);
    private static final Color ACCENT_GREEN = new Color(34, 197,  94);
    private static final Color ACCENT_PURPLE= new Color(139,  92, 246);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_MUTED   = new Color(148, 163, 184);
    private static final Color HEADER_BG    = new Color(10,  22,  50);
    private static final Color INPUT_BG     = new Color(15,  30,  65);

    // ── Fonts ────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BTN      = new Font("Segoe UI", Font.BOLD,  14);
    private static final Font FONT_BTN_SUB  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_SECTION  = new Font("Segoe UI", Font.BOLD,  11);

    // ════════════════════════════════════════════════════════════════════════
    public AdminPanel() {
        setTitle("Admin Panel – Auditorium Management");
        setSize(800, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Root with radial glow background
        JPanel root = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                RadialGradientPaint rp = new RadialGradientPaint(
                    new Point2D.Float(150, 100), 350,
                    new float[]{0f, 1f},
                    new Color[]{new Color(139, 92, 246, 40), new Color(13, 27, 57, 0)});
                g2.setPaint(rp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBackground(BG_DARK);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildCenter(), BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── HEADER ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(255, 255, 255, 8));
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(18, 32, 18, 32));

        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);

        // Icon badge
        JLabel icon = new JLabel("🛡") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(80, 40, 160));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        icon.setPreferredSize(new Dimension(52, 52));
        icon.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        JLabel lTitle = new JLabel("Admin Panel");
        lTitle.setFont(FONT_TITLE);
        lTitle.setForeground(TEXT_PRIMARY);

        JLabel lSub = new JLabel("Manage access & bookings");
        lSub.setFont(FONT_SUBTITLE);
        lSub.setForeground(TEXT_MUTED);

        titleStack.add(lTitle);
        titleStack.add(lSub);

        left.add(icon,       BorderLayout.WEST);
        left.add(titleStack, BorderLayout.CENTER);
        header.add(left, BorderLayout.WEST);
        return header;
    }

    // ── CENTER ───────────────────────────────────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 24));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(28, 40, 10, 40));

        // Section label
        JLabel sectionLbl = new JLabel("QUICK ACTIONS");
        sectionLbl.setFont(FONT_SECTION);
        sectionLbl.setForeground(TEXT_MUTED);
        sectionLbl.setBorder(new EmptyBorder(0, 2, 0, 0));
        center.add(sectionLbl, BorderLayout.NORTH);

        // Action cards grid (2 columns)
        JPanel grid = new JPanel(new GridLayout(1, 2, 20, 0));
        grid.setOpaque(false);

        grid.add(buildActionCard(
            "🗑",
            "Delete Booking",
            "Remove a reservation by organizer name & department",
            ACCENT_RED,
            new Color(80, 20, 20),
            e -> deleteBooking()
        ));

        grid.add(buildActionCard(
            "📊",
            "View Reports",
            "Analytics & booking logs for all events",
            ACCENT_GREEN,
            new Color(15, 60, 35),
            e -> { new ViewReports().setVisible(true); dispose(); }
        ));

        center.add(grid, BorderLayout.CENTER);
        return center;
    }

    // ── Action card (like Dashboard quick-action cards) ───────────────────────
    private JPanel buildActionCard(String emoji, String title, String subtitle,
                                   Color accent, Color iconBg, ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Hover glow
                if (getClientProperty("hovered") != null) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(),
                                         accent.getBlue(), 20));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                }
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                // Accent bar at bottom
                g2.setColor(accent);
                g2.fillRoundRect(0, getHeight()-4, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(28, 28, 32, 28));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Hover effect
        card.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.putClientProperty("hovered", true);
                card.repaint();
            }
            public void mouseExited(MouseEvent e) {
                card.putClientProperty("hovered", null);
                card.repaint();
            }
            public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
        });

        // Top: icon badge + arrow
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel iconLbl = new JLabel(emoji) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(iconBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLbl.setPreferredSize(new Dimension(60, 60));
        iconLbl.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel arrow = new JLabel("›");
        arrow.setFont(new Font("Segoe UI", Font.BOLD, 22));
        arrow.setForeground(TEXT_MUTED);

        top.add(iconLbl, BorderLayout.WEST);
        top.add(arrow,   BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        // Text stack
        JPanel textStack = new JPanel(new GridLayout(2, 1, 0, 6));
        textStack.setOpaque(false);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_BTN);
        titleLbl.setForeground(TEXT_PRIMARY);

        JLabel subLbl = new JLabel("<html>" + subtitle + "</html>");
        subLbl.setFont(FONT_BTN_SUB);
        subLbl.setForeground(TEXT_MUTED);

        textStack.add(titleLbl);
        textStack.add(subLbl);
        card.add(textStack, BorderLayout.CENTER);

        return card;
    }

    // ── FOOTER ───────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 40, 24, 40));

        JButton btnBack = makeBtn("← Back to Dashboard", CARD_BG, TEXT_MUTED, CARD_BORDER);
        btnBack.addActionListener(e -> { new Dashboard().setVisible(true); dispose(); });

        footer.add(btnBack);
        return footer;
    }

    // ── Button helper ────────────────────────────────────────────────────────
    private JButton makeBtn(String text, Color bg, Color fg, Color border) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed()  ? bg.darker()
                           : getModel().isRollover() ? bg.brighter()
                           : bg;
                g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Delete Booking logic (styled input dialog) ───────────────────────────
    private void deleteBooking() {
        // Custom dark-themed input panel
        JPanel panel = new JPanel(new GridLayout(4, 1, 0, 8)) {
            protected void paintComponent(Graphics g) {
                g.setColor(CARD_BG);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel lName = new JLabel("Organizer Name:");
        lName.setForeground(TEXT_MUTED);
        lName.setFont(FONT_BTN_SUB);

        JTextField tfName = new JTextField();
        tfName.setBackground(INPUT_BG);
        tfName.setForeground(TEXT_PRIMARY);
        tfName.setCaretColor(ACCENT_BLUE);
        tfName.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER),
            new EmptyBorder(6, 10, 6, 10)));

        JLabel lDept = new JLabel("Department:");
        lDept.setForeground(TEXT_MUTED);
        lDept.setFont(FONT_BTN_SUB);

        JTextField tfDept = new JTextField();
        tfDept.setBackground(INPUT_BG);
        tfDept.setForeground(TEXT_PRIMARY);
        tfDept.setCaretColor(ACCENT_BLUE);
        tfDept.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER),
            new EmptyBorder(6, 10, 6, 10)));

        panel.add(lName);
        panel.add(tfName);
        panel.add(lDept);
        panel.add(tfDept);

        UIManager.put("OptionPane.background",        CARD_BG);
        UIManager.put("Panel.background",             CARD_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);

        int result = JOptionPane.showConfirmDialog(
            this, panel, "Delete Booking",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String name = tfName.getText().trim();
        String dept = tfDept.getText().trim();

        if (name.isEmpty() || dept.isEmpty()) {
            showToast("Please enter both Name and Department.", ACCENT_RED);
            return;
        }

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/auditorium_db", "root", "namita")) {

            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM bookings WHERE organizer_name = ? AND department = ?");
            ps.setString(1, name);
            ps.setString(2, dept);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                showToast("✅  Booking deleted successfully!", ACCENT_GREEN);
            } else {
                showToast("⚠  No booking found for given details.", ACCENT_RED);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            showToast("DB Error: " + ex.getMessage(), ACCENT_RED);
        }
    }

    // ── Simple toast-style message dialog ────────────────────────────────────
    private void showToast(String message, Color accent) {
        JDialog toast = new JDialog(this, false);
        toast.setUndecorated(true);
        toast.setSize(380, 64);
        toast.setLocationRelativeTo(this);

        JPanel p = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(accent);
                g2.fillRoundRect(0, getHeight()-3, getWidth(), 3, 3, 3);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(14, 20, 14, 20));

        JLabel lbl = new JLabel(message);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(TEXT_PRIMARY);
        p.add(lbl, BorderLayout.CENTER);

        toast.setContentPane(p);
        toast.setBackground(new Color(0, 0, 0, 0));
        toast.setVisible(true);

        // Auto-close after 2.5 seconds
        new Timer(2500, e -> toast.dispose()).start();
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(AdminPanel::new);
    }
}