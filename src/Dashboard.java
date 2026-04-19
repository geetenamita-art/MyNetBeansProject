import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import com.formdev.flatlaf.FlatDarkLaf;

public class Dashboard extends JFrame {

    // ── Colors ────────────────────────────────────────────────────
    static final Color BG_DARK      = new Color(0x0F1B3D);
    static final Color BG_PANEL     = new Color(0x1A2F6E);
    static final Color CARD_BG      = new Color(255, 255, 255, 22);
    static final Color CARD_BORDER  = new Color(255, 255, 255, 36);
    static final Color TEXT_PRIMARY = new Color(0xF0F4FF);
    static final Color TEXT_MUTED   = new Color(255, 255, 255, 115);
    static final Color ACCENT_BLUE  = new Color(0x4A90E2);
    static final Color ACCENT_ORG   = new Color(0xF5A623);
    static final Color ACCENT_GREEN = new Color(0x27AE60);
    static final Color ACCENT_PURP  = new Color(0x8E44E6);

    JLabel lblTotal, lblToday, lblSlots, lblClock;

    public Dashboard() {
        try { FlatDarkLaf.setup(); UIManager.setLookAndFeel(new FlatDarkLaf()); }
        catch (Exception ignored) {}

        setTitle("Auditorium Management");
        setSize(1060, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(BG_DARK);

        // ── Root with gradient background ──────────────────────────
        GradientPanel root = new GradientPanel();
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // ── HEADER ──────────────────────────────────────────────────
        root.add(buildHeader(), BorderLayout.NORTH);

        // ── CENTER: stats + actions ─────────────────────────────────
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(20, 36, 24, 36));

        center.add(buildStatsRow());
        center.add(Box.createVerticalStrut(16));
        center.add(buildStatusBar());
        center.add(Box.createVerticalStrut(18));
        center.add(buildActionsSection());

        root.add(center, BorderLayout.CENTER);

        loadDashboardData();
        startClock();
        setVisible(true);
    }

    // ── Header ─────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(26, 36, 16, 36));

        // Logo circle + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("🎭") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 38));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        logo.setPreferredSize(new Dimension(44, 44));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        logo.setVerticalAlignment(SwingConstants.CENTER);
        left.add(logo);
        left.add(Box.createHorizontalStrut(14));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel h1 = new JLabel("Auditorium Management Dashboard");
        h1.setFont(new Font("Segoe UI", Font.BOLD, 20));
        h1.setForeground(TEXT_PRIMARY);
        JLabel sub = new JLabel("Real-time booking and event overview");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);
        titles.add(h1);
        titles.add(sub);
        left.add(titles);

        header.add(left, BorderLayout.CENTER);

        // Divider at bottom
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(header, BorderLayout.CENTER);
        wrapper.add(buildDivider(), BorderLayout.SOUTH);
        return wrapper;
    }

    // ── Stats row (3 cards) ─────────────────────────────────────────
    private JPanel buildStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);

        StatCard c1 = new StatCard("Total Bookings", "0", ACCENT_BLUE, "📋", "+3 today");
        lblTotal = c1.valueLabel;
        StatCard c2 = new StatCard("Today's Events", "0", ACCENT_ORG, "📅", null);
        lblToday = c2.valueLabel;
        StatCard c3 = new StatCard("Available Slots", "0", ACCENT_GREEN, "✅", null);
        lblSlots = c3.valueLabel;

        row.add(c1);
        row.add(c2);
        row.add(c3);
        return row;
    }

    // ── Status bar ──────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 13));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(CARD_BORDER);
                g2.setStroke(new BasicStroke(0.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(10, 16, 10, 16));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);

        // Pulsing dot
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dot.setForeground(new Color(0x4ADE80));
        left.add(dot);

        JLabel status = new JLabel("Database connected — auditorium_db is live");
        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        status.setForeground(TEXT_MUTED);
        left.add(status);

        lblClock = new JLabel("--:--:--");
        lblClock.setFont(new Font("Segoe UI Mono", Font.PLAIN, 11));
        lblClock.setForeground(new Color(255, 255, 255, 80));

        bar.add(left, BorderLayout.WEST);
        bar.add(lblClock, BorderLayout.EAST);
        return bar;
    }

    // ── Actions section ─────────────────────────────────────────────
    private JPanel buildActionsSection() {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));

        JLabel label = new JLabel("QUICK ACTIONS");
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(new Color(255, 255, 255, 90));
        label.setBorder(new EmptyBorder(0, 0, 12, 0));
        section.add(label);

        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);

        ActionCard btnBook = new ActionCard("Book Auditorium", "New reservation", "🗓", ACCENT_BLUE);
        btnBook.addActionListener(e -> { new BookAuditorium().setVisible(true); dispose(); });

        ActionCard btnAdmin = new ActionCard("Admin Panel", "Manage access", "🛡", ACCENT_PURP);
        btnAdmin.addActionListener(e -> { new AdminPanel().setVisible(true); dispose(); });

        ActionCard btnReport = new ActionCard("View Reports", "Analytics & logs", "📊", ACCENT_GREEN);
        btnReport.addActionListener(e -> { new ViewReports().setVisible(true); dispose(); });

        row.add(btnBook);
        row.add(btnAdmin);
        row.add(btnReport);
        section.add(row);
        return section;
    }

    // ── Live clock ──────────────────────────────────────────────────
    private void startClock() {
        Timer t = new Timer(1000, e -> {
            lblClock.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        });
        t.start();
    }

    // ── Database ────────────────────────────────────────────────────
    private void loadDashboardData() {
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/auditorium_db", "root", "namita")) {

            PreparedStatement ps1 = con.prepareStatement("SELECT COUNT(*) FROM bookings");
            ResultSet rs1 = ps1.executeQuery();
            if (rs1.next()) lblTotal.setText(String.valueOf(rs1.getInt(1)));

            PreparedStatement ps2 = con.prepareStatement(
                    "SELECT COUNT(*) FROM bookings WHERE booking_date = CURDATE()");
            ResultSet rs2 = ps2.executeQuery();
            if (rs2.next()) lblToday.setText(String.valueOf(rs2.getInt(1)));

            int totalSlots = 10;
            PreparedStatement ps3 = con.prepareStatement(
                    "SELECT COUNT(*) FROM bookings WHERE booking_date = CURDATE()");
            ResultSet rs3 = ps3.executeQuery();
            if (rs3.next()) lblSlots.setText(String.valueOf(totalSlots - rs3.getInt(1)));

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private JPanel buildDivider() {
        JPanel d = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(255, 255, 255, 26));
                g.fillRect(36, 0, getWidth() - 72, 1);
            }
        };
        d.setOpaque(false);
        d.setPreferredSize(new Dimension(0, 1));
        return d;
    }

    // ════════════════════════════════════════════════════════════════
    //  Inner classes
    // ════════════════════════════════════════════════════════════════

    /** Gradient background panel */
    static class GradientPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            // Main gradient
            GradientPaint gp = new GradientPaint(0, 0, BG_DARK, getWidth(), getHeight(), new Color(0x0D1F4A));
            g2.setPaint(gp);
            g2.fillRect(0, 0, getWidth(), getHeight());
            // Subtle blue glow left
            g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(getWidth() * 0.2f, getHeight() * 0.5f),
                getWidth() * 0.4f,
                new float[]{0f, 1f},
                new Color[]{new Color(80, 120, 255, 30), new Color(0, 0, 0, 0)}
            ));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Glassmorphism stat card */
    static class StatCard extends JPanel {
        JLabel valueLabel;
        Color accent;

        StatCard(String title, String value, Color accent, String icon, String trend) {
            this.accent = accent;
            setOpaque(false);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(22, 22, 22, 22));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            // Icon badge
            JLabel ico = new JLabel(icon);
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
            ico.setPreferredSize(new Dimension(38, 38));
            ico.setHorizontalAlignment(SwingConstants.CENTER);

            // Value
            valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
            valueLabel.setForeground(Color.WHITE);

            // Title
            JLabel lbl = new JLabel(title.toUpperCase());
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
            lbl.setForeground(new Color(255, 255, 255, 130));

            // Top row
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(ico, BorderLayout.WEST);
            if (trend != null) {
                JLabel trendLbl = new JLabel(trend);
                trendLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                trendLbl.setForeground(new Color(0x4ADE80));
                top.add(trendLbl, BorderLayout.EAST);
            }

            add(top, BorderLayout.NORTH);
            add(valueLabel, BorderLayout.CENTER);
            add(lbl, BorderLayout.SOUTH);

            // Hover
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { repaint(); }
                @Override public void mouseExited(MouseEvent e)  { repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean hover = getMousePosition() != null;
            // Card bg
            g2.setColor(hover ? new Color(255, 255, 255, 34) : CARD_BG);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            // Border
            g2.setColor(hover ? new Color(255, 255, 255, 64) : CARD_BORDER);
            g2.setStroke(new BasicStroke(0.5f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            // Accent bottom bar
            g2.setColor(accent);
            g2.fillRoundRect(0, getHeight() - 3, getWidth(), 3, 0, 0);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Action button card */
    static class ActionCard extends JPanel {
        private final java.util.List<ActionListener> listeners = new java.util.ArrayList<>();
        private boolean hover = false;

        ActionCard(String title, String subtitle, String icon, Color accent) {
            setOpaque(false);
            setLayout(new BorderLayout(12, 0));
            setBorder(new EmptyBorder(16, 18, 16, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel ico = new JLabel(icon);
            ico.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 17));
            ico.setHorizontalAlignment(SwingConstants.CENTER);
            ico.setPreferredSize(new Dimension(36, 36));
            ico.setOpaque(true);
            ico.setBackground(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 60));
            ico.setBorder(new EmptyBorder(0, 0, 0, 0));

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel t = new JLabel(title);
            t.setFont(new Font("Segoe UI", Font.BOLD, 13));
            t.setForeground(TEXT_PRIMARY);
            JLabel s = new JLabel(subtitle);
            s.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            s.setForeground(TEXT_MUTED);
            text.add(t);
            text.add(s);

            JLabel arrow = new JLabel("›");
            arrow.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            arrow.setForeground(new Color(255, 255, 255, 60));

            add(ico, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
            add(arrow, BorderLayout.EAST);

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e)  { hover = false; repaint(); }
                @Override public void mouseClicked(MouseEvent e) {
                    listeners.forEach(l -> l.actionPerformed(new ActionEvent(ActionCard.this, ActionEvent.ACTION_PERFORMED, "")));
                }
            });
        }

        void addActionListener(ActionListener l) { listeners.add(l); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hover ? new Color(255, 255, 255, 28) : new Color(255, 255, 255, 15));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.setColor(hover ? new Color(255, 255, 255, 50) : CARD_BORDER);
            g2.setStroke(new BasicStroke(0.5f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Dashboard::new);
    }
}