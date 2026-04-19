import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.sql.*;

public class BookAuditorium extends JFrame {

    // ── Palette (mirrors Dashboard) ──────────────────────────────────────────
    private static final Color BG_DARK      = new Color(13,  27,  57);
    private static final Color CARD_BG      = new Color(20,  40,  80);
    private static final Color CARD_BORDER  = new Color(40,  65, 110);
    private static final Color ACCENT_BLUE  = new Color(59, 130, 246);
    private static final Color ACCENT_GREEN = new Color(34, 197,  94);
    private static final Color ACCENT_RED   = new Color(239,  68,  68);
    private static final Color ACCENT_GOLD  = new Color(234, 179,   8);
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);
    private static final Color TEXT_MUTED   = new Color(148, 163, 184);
    private static final Color INPUT_BG     = new Color(15,  30,  65);
    private static final Color HEADER_BG    = new Color(10,  22,  50);

    // ── Fonts ────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE    = new Font("Segoe UI", Font.BOLD,  26);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SECTION  = new Font("Segoe UI", Font.BOLD,  11);
    private static final Font FONT_LABEL    = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_INPUT    = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font FONT_BTN      = new Font("Segoe UI", Font.BOLD,  13);

    // ── Fields ───────────────────────────────────────────────────────────────
    private JTextField txtName, txtDept, txtDate;
    private JRadioButton rbSeminar, rbCultural;
    private JComboBox<String> cmbTime;

    // ════════════════════════════════════════════════════════════════════════
    public BookAuditorium() {
        setTitle("Book Auditorium – Auditorium Management");
        setSize(800, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Root
        JPanel root = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                RadialGradientPaint rp = new RadialGradientPaint(
                    new Point2D.Float(200, 120), 380,
                    new float[]{0f, 1f},
                    new Color[]{new Color(59,130,246,45), new Color(13,27,57,0)});
                g2.setPaint(rp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBackground(BG_DARK);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildForm(),   BorderLayout.CENTER);
        root.add(buildFooter(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── HEADER ───────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(255,255,255,8));
                g.fillRect(0, getHeight()-1, getWidth(), 1);
            }
        };
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(18, 32, 18, 32));

        JPanel left = new JPanel(new BorderLayout(14, 0));
        left.setOpaque(false);

        // Icon badge
        JLabel icon = new JLabel("🎭") {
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

        JLabel lTitle = new JLabel("Book Auditorium");
        lTitle.setFont(FONT_TITLE);
        lTitle.setForeground(TEXT_PRIMARY);

        JLabel lSub = new JLabel("New reservation");
        lSub.setFont(FONT_SUBTITLE);
        lSub.setForeground(TEXT_MUTED);

        titleStack.add(lTitle);
        titleStack.add(lSub);

        left.add(icon,       BorderLayout.WEST);
        left.add(titleStack, BorderLayout.CENTER);
        header.add(left, BorderLayout.WEST);
        return header;
    }

    // ── FORM ─────────────────────────────────────────────────────────────────
    private JPanel buildForm() {
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(new EmptyBorder(22, 28, 10, 28));

        form.add(buildOrganizerCard());
        form.add(Box.createVerticalStrut(14));
        form.add(buildEventTypeCard());
        form.add(Box.createVerticalStrut(14));
        form.add(buildDateTimeCard());

        return form;
    }

    // ── Section: Organizer Details ───────────────────────────────────────────
    private JPanel buildOrganizerCard() {
        JPanel card = makeCard(ACCENT_BLUE);
        card.setLayout(new BorderLayout(0, 14));

        card.add(sectionLabel("👤  ORGANIZER DETAILS", ACCENT_BLUE), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 2, 16, 12));
        fields.setOpaque(false);

        fields.add(fieldLabel("Organizer Name"));
        txtName = styledField();
        fields.add(txtName);

        fields.add(fieldLabel("Department"));
        txtDept = styledField();
        fields.add(txtDept);

        card.add(fields, BorderLayout.CENTER);
        return card;
    }

    // ── Section: Event Type ──────────────────────────────────────────────────
    private JPanel buildEventTypeCard() {
        JPanel card = makeCard(ACCENT_GOLD);
        card.setLayout(new BorderLayout(0, 14));

        card.add(sectionLabel("🎭  EVENT TYPE", ACCENT_GOLD), BorderLayout.NORTH);

        JPanel rbRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 0));
        rbRow.setOpaque(false);

        rbSeminar  = styledRadio("📚  Seminar");
        rbCultural = styledRadio("🎨  Cultural");

        ButtonGroup bg = new ButtonGroup();
        bg.add(rbSeminar);
        bg.add(rbCultural);

        rbRow.add(rbSeminar);
        rbRow.add(rbCultural);
        card.add(rbRow, BorderLayout.CENTER);
        return card;
    }

    // ── Section: Date & Time ─────────────────────────────────────────────────
    private JPanel buildDateTimeCard() {
        JPanel card = makeCard(ACCENT_GREEN);
        card.setLayout(new BorderLayout(0, 14));

        card.add(sectionLabel("📅  DATE & TIME", ACCENT_GREEN), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 2, 16, 12));
        fields.setOpaque(false);

        fields.add(fieldLabel("Select Date  (YYYY-MM-DD)"));
        txtDate = styledField();
        fields.add(txtDate);

        fields.add(fieldLabel("Time Slot"));

        String[] times = {"09:30 to 11:30", "11:30 to 01:00", "02:00 to 04:00", "04:00 to 06:00"};
        cmbTime = new JComboBox<>(times);
        cmbTime.setFont(FONT_INPUT);
        cmbTime.setBackground(INPUT_BG);
        cmbTime.setForeground(TEXT_PRIMARY);
        cmbTime.setBorder(new EmptyBorder(6, 10, 6, 10));
        cmbTime.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        fields.add(cmbTime);

        card.add(fields, BorderLayout.CENTER);
        return card;
    }

    // ── FOOTER ───────────────────────────────────────────────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(10, 28, 22, 28));

        JButton btnBack   = makeBtn("← Back",            CARD_BG,      TEXT_MUTED,   CARD_BORDER);
        JButton btnReport = makeBtn("View Reports",       CARD_BG,      ACCENT_BLUE,  ACCENT_BLUE);
        JButton btnBook   = makeBtn("✔  Book Auditorium", ACCENT_BLUE,  Color.WHITE,  ACCENT_BLUE);

        btnBack  .addActionListener(e -> { new Dashboard().setVisible(true); dispose(); });
        btnReport.addActionListener(e -> { new ViewReports().setVisible(true); dispose(); });
        btnBook  .addActionListener(e -> bookAuditorium());

        footer.add(btnBack);
        footer.add(btnReport);
        footer.add(btnBook);
        return footer;
    }

    // ── Booking logic ────────────────────────────────────────────────────────
    private void bookAuditorium() {
        String name      = txtName.getText().trim();
        String dept      = txtDept.getText().trim();
        String date      = txtDate.getText().trim();
        String timeSlot  = (String) cmbTime.getSelectedItem();
        String eventType = rbSeminar.isSelected()  ? "Seminar"
                         : rbCultural.isSelected() ? "Cultural" : "";

        if (name.isEmpty() || dept.isEmpty() || date.isEmpty() || eventType.isEmpty()) {
            showToast("⚠  Please fill in all fields!", ACCENT_RED);
            return;
        }

        try (Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3307/auditorium_db", "root", "namita")) {

            PreparedStatement check = con.prepareStatement(
                "SELECT COUNT(*) FROM bookings WHERE event_date = ? AND time_slot = ?");
            check.setString(1, date);
            check.setString(2, timeSlot);
            ResultSet rs = check.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                showToast("❌  Slot already booked! Choose a different date or time.", ACCENT_RED);
            } else {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO bookings (organizer_name, department, event_type, event_date, time_slot) VALUES (?,?,?,?,?)");
                ps.setString(1, name);
                ps.setString(2, dept);
                ps.setString(3, eventType);
                ps.setString(4, date);
                ps.setString(5, timeSlot);
                ps.executeUpdate();
                showToast("✅  Booking Successful! Auditorium reserved for " + name + ".", ACCENT_GREEN);
                // Clear fields after successful booking
                txtName.setText("");
                txtDept.setText("");
                txtDate.setText("");
                rbSeminar.setSelected(false);
                rbCultural.setSelected(false);
            }

        } catch (SQLException ex) {
            showToast("DB Error: " + ex.getMessage(), ACCENT_RED);
        }
    }

    // ── Toast popup — always visible, auto-dismisses after 3 seconds ─────────
    private void showToast(String message, Color accent) {
        JDialog toast = new JDialog(this, false);
        toast.setUndecorated(true);
        toast.setSize(520, 70);
        toast.setLocationRelativeTo(this);   // centres on the BookAuditorium window

        JPanel p = new JPanel(new BorderLayout(14, 0)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Card background
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                // Left accent stripe
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                // Bottom accent bar
                g2.fillRoundRect(0, getHeight()-3, getWidth(), 3, 3, 3);
                // Border
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(16, 20, 16, 20));

        // Icon dot
        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.BOLD, 18));
        dot.setForeground(accent);

        JLabel lbl = new JLabel(message);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lbl.setForeground(TEXT_PRIMARY);

        p.add(dot, BorderLayout.WEST);
        p.add(lbl, BorderLayout.CENTER);

        toast.setContentPane(p);
        toast.setBackground(new Color(0, 0, 0, 0));
        toast.setVisible(true);
        toast.toFront();

        // Auto-close after 3 seconds
        Timer timer = new Timer(3000, e -> toast.dispose());
        timer.setRepeats(false);
        timer.start();
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    /** Dark card with rounded corners and a coloured bottom accent bar */
    private JPanel makeCard(Color accent) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.setColor(accent);
                g2.fillRoundRect(0, getHeight()-4, getWidth(), 4, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.setBorder(new EmptyBorder(16, 20, 20, 20));
        return card;
    }

    /** Muted uppercase section label with accent dot */
    private JLabel sectionLabel(String text, Color accent) {
        JLabel l = new JLabel(text) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, getHeight()/2-4, 8, 8);
                g2.dispose();
            }
        };
        l.setBorder(new EmptyBorder(0, 14, 6, 0)); // space for dot
        l.setFont(FONT_SECTION);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JTextField styledField() {
        JTextField tf = new JTextField() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(INPUT_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_BLUE);
        tf.setFont(FONT_INPUT);
        tf.setBorder(new EmptyBorder(7, 12, 7, 12));
        return tf;
    }

    private JRadioButton styledRadio(String text) {
        JRadioButton rb = new JRadioButton(text);
        rb.setOpaque(false);
        rb.setForeground(TEXT_PRIMARY);
        rb.setFont(FONT_INPUT);
        rb.setFocusPainted(false);
        rb.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return rb;
    }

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

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(BookAuditorium::new);
    }
}