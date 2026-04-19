import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class ViewReports extends JFrame {

    // ── Palette (mirrors Dashboard) ──────────────────────────────────────────
    private static final Color BG_DARK      = new Color(13,  27,  57);   // deep navy
    private static final Color CARD_BG      = new Color(20,  40,  80);   // card surface
    private static final Color CARD_BORDER  = new Color(40,  65, 110);   // subtle border
    private static final Color ACCENT_BLUE  = new Color(59, 130, 246);   // primary blue
    private static final Color ACCENT_GREEN = new Color(34, 197,  94);   // available-slots green
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_MUTED   = new Color(148, 163, 184);
    private static final Color ROW_EVEN     = new Color(20,  40,  80);
    private static final Color ROW_ODD      = new Color(26,  50,  95);
    private static final Color ROW_SEL      = new Color(59, 130, 246,  80);
    private static final Color HEADER_BG    = new Color(15,  30,  65);

    // ── Fonts ────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_LABEL    = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_INPUT    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_TABLE    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_HEADER   = new Font("Segoe UI", Font.BOLD,  12);
    private static final Font FONT_BTN      = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font FONT_STAT_NUM = new Font("Segoe UI", Font.BOLD,  34);
    private static final Font FONT_STAT_LBL = new Font("Segoe UI", Font.BOLD,  11);

    // ── State ────────────────────────────────────────────────────────────────
    private JTable table;
    private JTextField txtSearch;
    private DefaultTableModel model;
    private JLabel lblTotal, lblSeminars, lblDepts;

    // ════════════════════════════════════════════════════════════════════════
    public ViewReports() {
        setTitle("View Reports – Auditorium Management");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Root panel with dark background
        JPanel root = new JPanel(new BorderLayout(0, 0)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // subtle radial glow at top-left (same as dashboard)
                RadialGradientPaint rp = new RadialGradientPaint(
                    new Point2D.Float(200, 100), 350,
                    new float[]{0f, 1f},
                    new Color[]{new Color(59, 130, 246, 40), new Color(13, 27, 57, 0)});
                g2.setPaint(rp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setBackground(BG_DARK);
        root.setBorder(new EmptyBorder(0, 0, 0, 0));
        setContentPane(root);

        root.add(buildHeader(),   BorderLayout.NORTH);
        root.add(buildCenter(),   BorderLayout.CENTER);
        root.add(buildFooter(),   BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── HEADER ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(255, 255, 255, 8));
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        header.setBackground(new Color(10, 22, 50));
        header.setBorder(new EmptyBorder(18, 32, 18, 32));

        // Left: icon + title stack
        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);

        // Icon badge
        JLabel icon = new JLabel("📊") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(30, 60, 120));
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

        JLabel lTitle = new JLabel("View Reports");
        lTitle.setFont(FONT_TITLE);
        lTitle.setForeground(TEXT_PRIMARY);

        JLabel lSub = new JLabel("Analytics & booking logs");
        lSub.setFont(FONT_SUBTITLE);
        lSub.setForeground(TEXT_MUTED);

        titleStack.add(lTitle);
        titleStack.add(lSub);

        left.add(icon,       BorderLayout.WEST);
        left.add(titleStack, BorderLayout.CENTER);

        header.add(left, BorderLayout.WEST);
        return header;
    }

    // ── CENTER (stat cards + search + table) ─────────────────────────────────
    private JPanel buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 0));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(20, 28, 0, 28));

        center.add(buildStatRow(),   BorderLayout.NORTH);
        center.add(buildTableArea(), BorderLayout.CENTER);

        return center;
    }

    // ── Stat cards row ───────────────────────────────────────────────────────
    private JPanel buildStatRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 16, 0));
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(0, 0, 20, 0));

        lblTotal    = new JLabel("–");
        lblSeminars = new JLabel("–");
        lblDepts    = new JLabel("–");

        row.add(buildStatCard("📋", lblTotal,    "TOTAL BOOKINGS",   ACCENT_BLUE));
        row.add(buildStatCard("🎭", lblSeminars, "SEMINARS / EVENTS", new Color(234, 179, 8)));
        row.add(buildStatCard("🏢", lblDepts,    "DEPARTMENTS",       ACCENT_GREEN));

        return row;
    }

    private JPanel buildStatCard(String emoji, JLabel numLabel, String caption, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                // accent bar at bottom
                g2.setColor(accent);
                g2.fillRoundRect(0, getHeight()-4, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(20, 22, 24, 22));

        // Top row: emoji + accent dot
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel emojiL = new JLabel(emoji);
        emojiL.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        emojiL.setForeground(TEXT_MUTED);
        top.add(emojiL, BorderLayout.WEST);

        card.add(top, BorderLayout.NORTH);

        // Number
        numLabel.setFont(FONT_STAT_NUM);
        numLabel.setForeground(TEXT_PRIMARY);
        card.add(numLabel, BorderLayout.CENTER);

        // Caption
        JLabel cap = new JLabel(caption);
        cap.setFont(FONT_STAT_LBL);
        cap.setForeground(TEXT_MUTED);
        card.add(cap, BorderLayout.SOUTH);

        return card;
    }

    // ── Table area (search + scroll pane) ───────────────────────────────────
    private JPanel buildTableArea() {
        JPanel area = new JPanel(new BorderLayout(0, 14)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 18, 18);
                g2.dispose();
            }
        };
        area.setOpaque(false);
        area.setBorder(new EmptyBorder(18, 20, 18, 20));

        area.add(buildSearchBar(), BorderLayout.NORTH);
        area.add(buildTable(),     BorderLayout.CENTER);

        return area;
    }

    // ── Search bar ──────────────────────────────────────────────────────────
    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 0, 12, 0));

        JLabel lbl = new JLabel("🔍");
        lbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        lbl.setForeground(TEXT_MUTED);

        txtSearch = new JTextField() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(15, 30, 65));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        txtSearch.setOpaque(false);
        txtSearch.setForeground(TEXT_PRIMARY);
        txtSearch.setCaretColor(ACCENT_BLUE);
        txtSearch.setFont(FONT_INPUT);
        txtSearch.setBorder(new EmptyBorder(8, 12, 8, 12));

        // Placeholder
        txtSearch.setText("Search by name, department, event…");
        txtSearch.setForeground(TEXT_MUTED);
        txtSearch.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (txtSearch.getForeground().equals(TEXT_MUTED)) {
                    txtSearch.setText("");
                    txtSearch.setForeground(TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().isEmpty()) {
                    txtSearch.setForeground(TEXT_MUTED);
                    txtSearch.setText("Search by name, department, event…");
                }
            }
        });

        // Live filter
        txtSearch.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterTable(txtSearch.getText());
            }
        });

        bar.add(lbl,       BorderLayout.WEST);
        bar.add(txtSearch, BorderLayout.CENTER);
        return bar;
    }

    // ── Table ────────────────────────────────────────────────────────────────
    private JScrollPane buildTable() {
        String[] cols = {"Organizer Name", "Department", "Event Type", "Date", "Time Slot"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(ROW_SEL);
                } else {
                    c.setBackground(row % 2 == 0 ? ROW_EVEN : ROW_ODD);
                }
                c.setForeground(TEXT_PRIMARY);
                if (c instanceof JLabel) ((JLabel) c).setBorder(new EmptyBorder(6, 12, 6, 12));
                return c;
            }
        };

        table.setBackground(ROW_EVEN);
        table.setForeground(TEXT_PRIMARY);
        table.setFont(FONT_TABLE);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(ROW_SEL);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFocusable(false);

        // Column header styling
        JTableHeader th = table.getTableHeader();
        th.setBackground(HEADER_BG);
        th.setForeground(TEXT_MUTED);
        th.setFont(FONT_HEADER);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, CARD_BORDER));
        th.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) th.getDefaultRenderer())
                .setHorizontalAlignment(SwingConstants.LEFT);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setOpaque(false);
        scroll.getViewport().setBackground(ROW_EVEN);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        scroll.getVerticalScrollBar().setBackground(CARD_BG);

        return scroll;
    }

    // ── FOOTER (buttons) ────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(16, 28, 20, 28));

        JButton btnBack = createBtn("← Back", CARD_BG, TEXT_MUTED, CARD_BORDER);
        JButton btnLoad = createBtn("Load Data", ACCENT_BLUE, Color.WHITE, ACCENT_BLUE);

        btnLoad.addActionListener(e -> loadData());
        btnBack.addActionListener(e -> {
            new Dashboard().setVisible(true);
            dispose();
        });

        footer.add(btnBack);
        footer.add(btnLoad);
        return footer;
    }

    private JButton createBtn(String text, Color bg, Color fg, Color border) {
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
        btn.setFont(FONT_BTN);
        btn.setForeground(fg);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(10, 24, 10, 24));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Data loading ─────────────────────────────────────────────────────────
    private void loadData() {
        model.setRowCount(0);
        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/auditorium_db", "root", "namita")) {

            String sql = "SELECT organizer_name, department, event_type, event_date, time_slot FROM bookings";
            ResultSet rs = con.prepareStatement(sql).executeQuery();

            int total = 0, seminars = 0;
            java.util.Set<String> depts = new java.util.HashSet<>();

            while (rs.next()) {
                String org   = rs.getString("organizer_name");
                String dept  = rs.getString("department");
                String event = rs.getString("event_type");
                String date  = rs.getString("event_date");
                String slot  = rs.getString("time_slot");

                model.addRow(new Object[]{org, dept, event, date, slot});
                total++;
                if ("Seminar".equalsIgnoreCase(event)) seminars++;
                if (dept != null) depts.add(dept);
            }

            lblTotal.setText(String.valueOf(total));
            lblSeminars.setText(String.valueOf(seminars));
            lblDepts.setText(String.valueOf(depts.size()));

        } catch (SQLException ex) {
            ex.printStackTrace();
            showError("Error loading data:\n" + ex.getMessage());
        }
    }

    // ── Search / filter ──────────────────────────────────────────────────────
    private void filterTable(String query) {
        if (query.isBlank() || query.equals("Search by name, department, event…")) {
            table.clearSelection();
            return;
        }
        String q = query.toLowerCase();
        table.clearSelection();
        for (int i = 0; i < table.getRowCount(); i++) {
            for (int j = 0; j < table.getColumnCount(); j++) {
                Object val = table.getValueAt(i, j);
                if (val != null && val.toString().toLowerCase().contains(q)) {
                    table.addRowSelectionInterval(i, i);
                    break;
                }
            }
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ── Minimal dark scroll bar ──────────────────────────────────────────────
    static class DarkScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        protected void configureScrollBarColors() {
            thumbColor      = new Color(60, 90, 150);
            trackColor      = new Color(20, 40, 80);
        }
        protected JButton createDecreaseButton(int o) { return zeroBtn(); }
        protected JButton createIncreaseButton(int o) { return zeroBtn(); }
        private JButton zeroBtn() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x+2, r.y+2, r.width-4, r.height-4, 8, 8);
            g2.dispose();
        }
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(trackColor);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(ViewReports::new);
    }
}