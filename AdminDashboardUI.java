import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

public class AdminDashboardUI extends JFrame {

    private int adminId;
    private String adminUsername;

    private JPanel mainContentPanel;
    private CardLayout cardLayout;

    // Keep references to management panels to call their methods
    private UserManagementPanel userManagementPanel;
    private CategoryManagementPanel categoryManagementPanel;
    private AddAdminDialog addAdminDialog;
    private AdminManagementPanel adminManagementPanel;
    private FamilyManagementPanel familyManagementPanel;

    public AdminDashboardUI(int adminId, String adminUsername) {
        super("Admin Dashboard - " + adminUsername);
        this.adminId = adminId;
        this.adminUsername = adminUsername;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 820);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 247, 250));

        add(createHeader(), BorderLayout.NORTH);
        add(createSideNavigation(), BorderLayout.WEST);

        // Main content wrapped in a layered pane for fade overlay support
        JLayeredPane layered = new JLayeredPane();
        layered.setLayout(new BorderLayout());
        layered.setBackground(new Color(245, 247, 250));

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(new Color(245, 247, 250));
        mainContentPanel.setOpaque(true);

        // Add action panels for Create, View, Delete, Manage
        mainContentPanel.add(createActionPanel("Create"), "CREATE_PANEL");
        mainContentPanel.add(createActionPanel("View"), "VIEW_PANEL");
        mainContentPanel.add(createActionPanel("Delete"), "DELETE_PANEL");
        mainContentPanel.add(createActionPanel("Manage"), "MANAGE_PANEL");

        // Add the actual content panels for viewing data
        userManagementPanel = new UserManagementPanel();
        categoryManagementPanel = new CategoryManagementPanel();
        adminManagementPanel = new AdminManagementPanel();
        familyManagementPanel = new FamilyManagementPanel(); // Instantiate
        mainContentPanel.add(userManagementPanel, "VIEW_USERS_PANEL");
        mainContentPanel.add(categoryManagementPanel, "VIEW_CATEGORIES_PANEL");
        mainContentPanel.add(adminManagementPanel, "VIEW_ADMINS_PANEL");
        mainContentPanel.add(familyManagementPanel, "VIEW_FAMILIES_PANEL");

        layered.add(mainContentPanel, BorderLayout.CENTER);
        add(layered, BorderLayout.CENTER);

        // Show default
        cardLayout.show(mainContentPanel, "HOME");

        setVisible(true);
    }

    // ---------------- HEADER ----------------
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));

        JLabel title = new JLabel("Administrator Control Panel");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.BLACK);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 5));
        right.setOpaque(false);

        JLabel welcome = new JLabel("Welcome, " + adminUsername);
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 15));

        JButton logout = new JButton("Logout");
        logout.setBackground(new Color(231, 76, 60));
        logout.setForeground(Color.WHITE);
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> logout());

        right.add(welcome);
        right.add(logout);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ---------------- SIDE NAV ----------------
    private JPanel createSideNavigation() {
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(new Color(36, 41, 46));
        nav.setBorder(BorderFactory.createEmptyBorder(28, 12, 12, 12));
        nav.setPreferredSize(new Dimension(160, getHeight()));

        nav.add(Box.createVerticalStrut(6));
        nav.add(createIconNavButton("Create", IconType.PLUS_CIRCLE, "CREATE_PANEL"));
        nav.add(Box.createVerticalStrut(12));
        nav.add(createIconNavButton("View", IconType.USERS, "VIEW_PANEL"));
        nav.add(Box.createVerticalStrut(12));
        nav.add(createIconNavButton("Delete", IconType.TRASH, "DELETE_PANEL"));
        nav.add(Box.createVerticalStrut(12));
        nav.add(createIconNavButton("Manage", IconType.GEAR, "MANAGE_PANEL"));

        return nav;
    }

    private JButton createIconNavButton(String text, IconType iconType, String cardName) {
        JButton btn = new JButton() {
            // Paint custom label (icon left, text centered-left)
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // background
                if (getModel().isPressed()) g2.setColor(new Color(55, 60, 66));
                else if (getModel().isRollover()) g2.setColor(new Color(50, 55, 60));
                else g2.setColor(new Color(45, 50, 55));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

                // icon
                IconPainter.paintIcon(g2, iconType, 14, (getHeight() - 18) / 2, 18, 18, Color.WHITE);

                // text
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                g2.setColor(Color.WHITE);
                g2.drawString(text, 44, getHeight() / 2 + 6);

                g2.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // hover effect (cursor handled by button style above)
        btn.addActionListener(e -> crossfadeShow(cardName));
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        return btn;
    }

    // ---------------- ACTION PANELS ----------------
    private JPanel createActionPanel(String actionType) {
        JPanel panel = new JPanel(new GridLayout(2, 2, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.setBackground(new Color(245, 247, 250));

        panel.add(createRoundedCard(actionType + " User", e -> handleUserAction(actionType)));
        panel.add(createRoundedCard(actionType + " Admin", e -> handleAdminAction(actionType)));
        panel.add(createRoundedCard(actionType + " Category", e -> handleCategoryAction(actionType)));
        panel.add(createRoundedCard(actionType + " Family", e -> handleFamilyAction(actionType)));

        return panel;
    }

    private RoundedCard createRoundedCard(String title, ActionListener action) {
        RoundedCard card = new RoundedCard(16, true);
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(300, 160));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));

        card.add(lbl);
        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                card.animateHover(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                card.animateHover(false);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.actionPerformed(new ActionEvent(card, ActionEvent.ACTION_PERFORMED, title));
            }
        });
        return card;
    }

    // ---------------- FADE TRANSITION ----------------
    private void crossfadeShow(String cardName) {
        // If cardName not present in card layout, just show (prevents exceptions).
        Component current = findVisibleCardComponent();
        if (current == null) {
            cardLayout.show(mainContentPanel, cardName);
            return;
        }

        // If it's the same card, do nothing.
        // Determine the currently visible card name (best-effort)
        if (isCardCurrentlyShown(cardName)) return;

        // Create images for crossfade
        BufferedImage before = createImageOfComponent(current);
        // make target visible offscreen to paint it (temporarily)
        cardLayout.show(mainContentPanel, cardName);
        Component target = findVisibleCardComponent();
        BufferedImage after = createImageOfComponent(target);

        // Revert to before while animation runs
        cardLayout.show(mainContentPanel, getCardNameOfComponent(current));

        // Overlay animation component
        FadeOverlay overlay = new FadeOverlay(before, after, progress -> {
            // on progress update: repaint overlay (handled inside overlay)
        }, () -> {
            // on complete: show final card
            cardLayout.show(mainContentPanel, cardName);
        });

        JRootPane root = getRootPane();
        JLayeredPane lp = root.getLayeredPane();
        Dimension size = mainContentPanel.getSize();
        Point loc = SwingUtilities.convertPoint(mainContentPanel.getParent(), mainContentPanel.getLocation(), lp);
        overlay.setBounds(loc.x, loc.y + getContentPane().getInsets().top, size.width, size.height);
        lp.add(overlay, JLayeredPane.POPUP_LAYER);
        overlay.start();
    }

    private Component findVisibleCardComponent() {
        for (Component comp : mainContentPanel.getComponents()) {
            if (comp.isVisible()) return comp;
        }
        return null;
    }

    private String getCardNameOfComponent(Component c) {
        for (java.util.Map.Entry<Object, Component> e : getCardMap(mainContentPanel).entrySet()) {
            if (e.getValue() == c) return e.getKey().toString();
        }
        return "HOME";
    }

    private boolean isCardCurrentlyShown(String cardName) {
        // Naive check: look up component for cardName and check if visible
        Component target = getCardMap(mainContentPanel).get(cardName);
        return target != null && target.isVisible();
    }

    // Access CardLayout's internal map via reflection-like approach (CardLayout stores mapping in parent)
    private java.util.Map<Object, Component> getCardMap(Container parent) {
        // Build a map by iterating children and comparing the constraint stored in layout's current order.
        // CardLayout doesn't expose keys easily; we'll build a map using the order we added.
        java.util.Map<Object, Component> map = new java.util.LinkedHashMap<>();
        for (Component c : parent.getComponents()) {
            // try to guess key from client property if set; else use class name fallback
            Object key = c.getName();
            if (key == null) key = c.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(c));
            map.put(key, c);
        }
        // However we add cards with explicit names earlier; to keep a usable fallback,
        // return a map with known names if present.
        // We'll try to detect the commonly used names used by this class:
        java.util.Map<Object, Component> known = new java.util.LinkedHashMap<>();
        known.put("CREATE_PANEL", mainContentPanel.getComponent(0));
        known.put("VIEW_PANEL", mainContentPanel.getComponent(1));
        known.put("DELETE_PANEL", mainContentPanel.getComponent(2));
        known.put("MANAGE_PANEL", mainContentPanel.getComponent(3));
        for (Component c : parent.getComponents()) {
            if (c.getClass().getSimpleName().equals("UserManagementPanel")) known.put("VIEW_USERS_PANEL", c);
            else if (c.getClass().getSimpleName().equals("CategoryManagementPanel")) known.put("VIEW_CATEGORIES_PANEL", c);
            else if (c.getClass().getSimpleName().equals("AdminManagementPanel")) known.put("VIEW_ADMINS_PANEL", c);
            else if (c.getClass().getSimpleName().equals("FamilyManagementPanel")) known.put("VIEW_FAMILIES_PANEL", c);
        }
        return known.isEmpty() ? map : known;
    }

    private boolean containsLabelWithText(Container c, String text) {
        for (Component cp : c.getComponents()) {
            if (cp instanceof JLabel) {
                if (((JLabel) cp).getText() != null && ((JLabel) cp).getText().contains(text)) return true;
            } else if (cp instanceof Container) {
                if (containsLabelWithText((Container) cp, text)) return true;
            }
        }
        return false;
    }

    private BufferedImage createImageOfComponent(Component comp) {
        Dimension d = comp.getSize();
        if (d.width <= 0 || d.height <= 0) {
            // fallback to mainContentPanel size
            d = mainContentPanel.getSize();
        }
        BufferedImage img = new BufferedImage(Math.max(1, d.width), Math.max(1, d.height), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        comp.paint(g2);
        g2.dispose();
        return img;
    }

    // ---------------- ACTION HANDLERS (UNCHANGED) ----------------
    private void handleUserAction(String actionType) {
        if ("Create".equals(actionType)) {
            userManagementPanel.addUser();
        } else if ("View".equals(actionType)) {
            crossfadeShow("VIEW_USERS_PANEL");
        } else if ("Delete".equals(actionType) || "Manage".equals(actionType)) {
            crossfadeShow("VIEW_USERS_PANEL");
            JOptionPane.showMessageDialog(this, "Select a user from the list and use the buttons at the bottom.", "User " + actionType, JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, actionType + " User functionality to be implemented.");
        }
    }

    private void handleAdminAction(String actionType) {
        if ("Create".equals(actionType)) {
            AddAdminDialog dialog = new AddAdminDialog(this);
            dialog.setVisible(true);
            if (dialog.isConfirmed()) {
                if (TransactionDAO.addAdmin(dialog.getUsername(), dialog.getPassword())) {
                    JOptionPane.showMessageDialog(this, "Admin account created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    adminManagementPanel.loadAdmins(); // Refresh the admin list
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to create admin account. The username might already exist.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if ("View".equals(actionType)) {
            crossfadeShow("VIEW_ADMINS_PANEL");
        } else if ("Delete".equals(actionType) || "Manage".equals(actionType)) {
            crossfadeShow("VIEW_ADMINS_PANEL");
            JOptionPane.showMessageDialog(this, "Select an admin from the list and use the buttons at the bottom.", "Admin " + actionType, JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, actionType + " Admin functionality to be implemented.");
        }
    }

    private void handleCategoryAction(String actionType) {
        if ("View".equals(actionType)) {
            crossfadeShow("VIEW_CATEGORIES_PANEL");
        } else if ("Create".equals(actionType)) {
            categoryManagementPanel.addCategory();
        } else if ("Delete".equals(actionType) || "Manage".equals(actionType)) {
            crossfadeShow("VIEW_CATEGORIES_PANEL");
            JOptionPane.showMessageDialog(this, "Select a category from the list and use the buttons at the bottom.", "Category " + actionType, JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, actionType + " Category functionality to be implemented.");
        }
    }

    private void handleFamilyAction(String actionType) {
        if ("View".equals(actionType)) {
            crossfadeShow("VIEW_FAMILIES_PANEL");
        } else if ("Create".equals(actionType)) {
            // Admin creating a family
            JTextField nameField = new JTextField();
            JTextField codeField = new JTextField();
            JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
            panel.add(new JLabel("Family Name:"));
            panel.add(nameField);
            panel.add(new JLabel("Family Code (unique):"));
            panel.add(codeField);

            int result = JOptionPane.showConfirmDialog(this, panel, "Admin: Create New Family", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                String familyName = nameField.getText().trim();
                String familyCode = codeField.getText().trim();
                if (!familyName.isEmpty() && !familyCode.isEmpty()) {
                    // Admin (ID `adminId`) is the creator
                    if (TransactionDAO.createFamily(familyName, familyCode, this.adminId)) {
                        JOptionPane.showMessageDialog(this, "Family created successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        familyManagementPanel.loadFamilies(); // Refresh the view
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to create family. Code might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        } else if ("Delete".equals(actionType) || "Manage".equals(actionType)) {
            crossfadeShow("VIEW_FAMILIES_PANEL");
            JOptionPane.showMessageDialog(this, "Select a family from the list and use the buttons at the bottom.", "Family " + actionType, JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, actionType + " Family functionality to be implemented.");
        }
    }

    private void logout() {
        new LogoutPage().setVisible(true);
        dispose();
    }
    
    public int getAdminId() {
        return this.adminId;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboardUI(1, "AdminUser"));
    }

    // ================= Helper Classes =================

    // Rounded panel with drop shadow and hover animation (scale + brightness)
    static class RoundedCard extends JPanel {
        private final int arc;
        private final boolean shadow;
        private float hoverProgress = 0f; // 0..1
        private Timer animTimer;

        public RoundedCard(int arc, boolean shadow) {
            this.arc = arc;
            this.shadow = shadow;
            setOpaque(false);
        }

        public void animateHover(boolean enter) {
            if (animTimer != null && animTimer.isRunning()) animTimer.stop();
            animTimer = new Timer(12, null);
            animTimer.addActionListener(e -> {
                if (enter) {
                    hoverProgress += 0.08f;
                    if (hoverProgress >= 1f) {
                        hoverProgress = 1f;
                        animTimer.stop();
                    }
                } else {
                    hoverProgress -= 0.08f;
                    if (hoverProgress <= 0f) {
                        hoverProgress = 0f;
                        animTimer.stop();
                    }
                }
                repaint();
            });
            animTimer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth(), h = getHeight();
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // subtle drop shadow
            if (shadow) {
                int shadowSize = 10;
                float alpha = 0.18f;
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha * (0.6f + 0.4f * hoverProgress)));
                g2.setColor(Color.black);
                g2.fillRoundRect(6, 6, w - 12, h - 12, arc + 6, arc + 6);
            }

            // main background (slightly brighten on hover)
            float brighten = 1f + 0.05f * hoverProgress;
            Color base = new Color(220, 230, 236);
            Color bg = new Color(
                    Math.min(255, (int) (base.getRed() * brighten)),
                    Math.min(255, (int) (base.getGreen() * brighten)),
                    Math.min(255, (int) (base.getBlue() * brighten))
            );

            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, w, h, arc, arc);

            // inner border
            g2.setColor(new Color(200, 210, 215));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

            // subtle scale transform when hovered (centered)
            if (hoverProgress > 0) {
                double scale = 1.0 + 0.02 * hoverProgress;
                int cx = w / 2, cy = h / 2;
                g2.translate(cx, cy);
                g2.scale(scale, scale);
                g2.translate(-cx, -cy);
                // After transforming we should redraw the content; but since we already painted bg
                // and border, the child components will be painted on top normally.
            }
            g2.dispose();
            super.paintComponent(g); // paint children (labels) on top
        }
    }

    // Fade overlay that crossfades two images
    static class FadeOverlay extends JComponent {
        private final BufferedImage before, after;
        private float alpha = 0f;
        private final Timer timer;
        private final Runnable onFinish;

        public FadeOverlay(BufferedImage before, BufferedImage after, java.util.function.Consumer<Float> onProgress, Runnable onFinish) {
            this.before = Objects.requireNonNull(before);
            this.after = Objects.requireNonNull(after);
            this.onFinish = onFinish;
            setOpaque(false);
            timer = new Timer(16, null);
            timer.addActionListener(e -> {
                alpha += 0.04f;
                if (alpha >= 1f) {
                    alpha = 1f;
                    timer.stop();
                    if (onFinish != null) onFinish.run();
                    SwingUtilities.invokeLater(() -> {
                        Container p = getParent();
                        if (p != null) p.remove(this);
                        if (p != null) p.repaint();
                    });
                }
                if (onProgress != null) onProgress.accept(alpha);
                repaint();
            });
        }

        public void start() {
            timer.start();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            // paint "after" as base
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            g2.drawImage(after, 0, 0, getWidth(), getHeight(), null);
            // paint "before" on top, fading out
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - alpha));
            g2.drawImage(before, 0, 0, getWidth(), getHeight(), null);
            g2.dispose();
        }
    }

    // Simple icon painter (drawn icons)
    enum IconType {PLUS_CIRCLE, USERS, TRASH, GEAR}

    static class IconPainter {
        static void paintIcon(Graphics2D g2, IconType type, int x, int y, int w, int h, Color color) {
            g2 = (Graphics2D) g2.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);

            switch (type) {
                case PLUS_CIRCLE -> {
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawOval(x, y, w, h);
                    int cx = x + w / 2, cy = y + h / 2;
                    g2.drawLine(cx, cy - 6, cx, cy + 6);
                    g2.drawLine(cx - 6, cy, cx + 6, cy);
                }
                case USERS -> {
                    // two heads + body
                    int hx = x + 4, hy = y + 2;
                    g2.fillOval(hx, hy, 8, 8);
                    g2.fillOval(hx + 10, hy, 8, 8);
                    g2.fillRoundRect(x + 2, y + 12, w - 4, 6, 6, 6);
                }
                case TRASH -> {
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(x + 4, y + 6, x + w - 4, y + 6); // lid
                    g2.drawLine(x + 6, y + 6, x + 8, y + h - 6);
                    g2.drawLine(x + w - 6, y + 6, x + w - 8, y + h - 6);
                    g2.drawRect(x + 8, y + 6, w - 16, h - 12);
                }
                case GEAR -> {
                    // simple gear-ish shape
                    int cx = x + w / 2, cy = y + h / 2;
                    for (int i = 0; i < 8; i++) {
                        double a = Math.toRadians(i * 45);
                        int sx = (int) (cx + Math.cos(a) * (w / 2.4));
                        int sy = (int) (cy + Math.sin(a) * (h / 2.4));
                        g2.fillOval(sx - 2, sy - 2, 4, 4);
                    }
                    g2.fillOval(cx - 5, cy - 5, 10, 10);
                }
            }
            g2.dispose();
        }
    }
}
