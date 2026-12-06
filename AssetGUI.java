// AssetGUI.java
// Graphical (window) version of the Cybersecurity Asset Inventory.
// Dark "hacker terminal" theme.
// It uses the SAME linked list (AssetLinkedList) as the console version.
// The window is only a nicer way to call the linked-list methods.

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class AssetGUI extends JFrame {

    private final AssetLinkedList list = new AssetLinkedList();
    private static final String FILE_NAME = "assets.txt";

    // ---------------- THEME COLORS ----------------
    static final Color BG     = new Color(8, 12, 10);       // almost black
    static final Color PANEL  = new Color(13, 20, 16);      // dark panel
    static final Color FIELD  = new Color(4, 9, 6);         // input boxes
    static final Color GREEN  = new Color(0, 255, 65);      // matrix green
    static final Color DIM    = new Color(0, 110, 40);      // borders
    static final Color CYAN   = new Color(0, 229, 255);
    static final Color RED    = new Color(255, 59, 59);
    static final Color AMBER  = new Color(255, 176, 0);
    static final Color PURPLE = new Color(190, 120, 255);
    static final Color SELECT = new Color(0, 75, 32);

    static final String MONO = pickMonoFont();

    static String pickMonoFont() {
        String[] wanted = {"Consolas", "Cascadia Mono", "Courier New"};
        String[] have = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String w : wanted)
            for (String h : have)
                if (h.equalsIgnoreCase(w)) return w;
        return Font.MONOSPACED;
    }

    static Font mono(int style, int size) {
        return new Font(MONO, style, size);
    }

    // Input fields
    private JTextField idField, nameField, ipField, searchField;
    private JComboBox<String> typeBox, statusBox;

    // Table that shows the assets
    private DefaultTableModel model;
    private JTable table;
    private JLabel infoLabel, titleLabel;

    // false = show all assets, true = show only "At Risk" assets
    private boolean showOnlyRisk = false;
    private boolean cursorOn = true;

    public AssetGUI() {
        super("root@asset-inventory:~$  Cybersecurity Asset Inventory Management System");
        list.loadFromFile(FILE_NAME);           // load saved records
        buildWindow();
        refreshTable();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1060, 680);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);            // center on screen
    }

    // =====================================================================
    // BUILD THE WINDOW
    // =====================================================================
    private void buildWindow() {
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // ---------- Title (with a blinking cursor) ----------
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.setBackground(BG);
        titleLabel = new JLabel("", SwingConstants.CENTER);
        titleLabel.setFont(mono(Font.BOLD, 26));
        titleLabel.setForeground(GREEN);
        JLabel sub = new JLabel("// singly linked list :: asset tracking :: security status monitor", SwingConstants.CENTER);
        sub.setFont(mono(Font.PLAIN, 13));
        sub.setForeground(CYAN);
        top.add(titleLabel);
        top.add(sub);
        add(top, BorderLayout.NORTH);
        updateTitle();
        new javax.swing.Timer(550, e -> { cursorOn = !cursorOn; updateTitle(); }).start();

        // ---------- Left side: form + buttons ----------
        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(300, 0));
        left.setBackground(BG);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(PANEL);
        form.setBorder(titled("[ ASSET DETAILS ]", GREEN));

        idField = styleField(new JTextField());
        nameField = styleField(new JTextField());
        ipField = styleField(new JTextField());
        typeBox = new JComboBox<>(new String[]{"Laptop", "Desktop", "Server", "Router", "Switch", "Firewall", "Other"});
        typeBox.setEditable(true);
        statusBox = new JComboBox<>(new String[]{"Secure", "At Risk", "Under Review"});
        styleCombo(typeBox);
        styleCombo(statusBox);

        addRow(form, "> asset_id", idField);
        addRow(form, "> asset_name", nameField);
        addRow(form, "> ip_address", ipField);
        addRow(form, "> device_type", typeBox);
        addRow(form, "> security_status", statusBox);
        fixHeight(form);
        left.add(form);
        left.add(Box.createVerticalStrut(10));

        JPanel buttons = new JPanel(new GridLayout(0, 2, 6, 6));
        buttons.setBackground(PANEL);
        buttons.setBorder(titled("[ ACTIONS ]", GREEN));

        JButton addBtn = neonButton("ADD", GREEN);
        JButton updateBtn = neonButton("UPDATE", CYAN);
        JButton deleteBtn = neonButton("DELETE", RED);
        JButton clearBtn = neonButton("CLEAR", new Color(150, 170, 160));
        JButton allBtn = neonButton("SHOW ALL", GREEN);
        JButton riskBtn = neonButton("AT RISK", AMBER);

        buttons.add(addBtn);    buttons.add(updateBtn);
        buttons.add(deleteBtn); buttons.add(clearBtn);
        buttons.add(allBtn);    buttons.add(riskBtn);
        fixHeight(buttons);
        left.add(buttons);
        left.add(Box.createVerticalStrut(10));

        // Search box
        JPanel searchPanel = new JPanel(new BorderLayout(6, 6));
        searchPanel.setBackground(PANEL);
        searchPanel.setBorder(titled("[ SEARCH BY ID ]", PURPLE));
        searchField = styleField(new JTextField());
        JButton searchBtn = neonButton("SEARCH", PURPLE);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.EAST);
        fixHeight(searchPanel);
        left.add(searchPanel);
        left.add(Box.createVerticalGlue());

        add(left, BorderLayout.WEST);

        // ---------- Center: table ----------
        model = new DefaultTableModel(
                new String[]{"ID", "NAME", "IP ADDRESS", "DEVICE TYPE", "STATUS"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;                   // user cannot type inside the table
            }
        };
        table = new JTable(model);
        table.setBackground(FIELD);
        table.setForeground(GREEN);
        table.setRowHeight(30);
        table.setFont(mono(Font.PLAIN, 14));
        table.setShowGrid(true);
        table.setGridColor(new Color(0, 60, 25));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.setSelectionBackground(SELECT);
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusRenderer());
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setReorderingAllowed(false);

        // When a row is clicked, copy its data into the form
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                idField.setText(model.getValueAt(r, 0).toString());
                nameField.setText(model.getValueAt(r, 1).toString());
                ipField.setText(model.getValueAt(r, 2).toString());
                typeBox.setSelectedItem(model.getValueAt(r, 3).toString());
                statusBox.setSelectedItem(model.getValueAt(r, 4).toString());
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(FIELD);
        scroll.setBackground(BG);
        scroll.setBorder(BorderFactory.createLineBorder(DIM, 1));
        add(scroll, BorderLayout.CENTER);

        // ---------- Bottom: summary line ----------
        infoLabel = new JLabel(" ");
        infoLabel.setFont(mono(Font.BOLD, 13));
        infoLabel.setForeground(GREEN);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(4, 2, 0, 0));
        add(infoLabel, BorderLayout.SOUTH);

        // ---------- Connect buttons to methods ----------
        addBtn.addActionListener(e -> addAsset());
        updateBtn.addActionListener(e -> updateAsset());
        deleteBtn.addActionListener(e -> deleteAsset());
        clearBtn.addActionListener(e -> clearForm());
        searchBtn.addActionListener(e -> searchAsset());
        searchField.addActionListener(e -> searchAsset());     // Enter key also searches
        allBtn.addActionListener(e -> { showOnlyRisk = false; refreshTable(); });
        riskBtn.addActionListener(e -> { showOnlyRisk = true; refreshTable(); });
    }

    // =====================================================================
    // THE OPERATIONS (they call the linked-list methods)
    // =====================================================================

    // ----- 1. ADD -----
    private void addAsset() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String ip = ipField.getText().trim();
        String type = String.valueOf(typeBox.getSelectedItem()).trim();
        String status = statusBox.getSelectedItem().toString();

        if (!validate(id, name, ip, type)) return;

        if (list.addAsset(id, name, ip, type, status)) {
            list.saveToFile(FILE_NAME);
            showOnlyRisk = false;
            refreshTable();
            clearForm();
            message("Asset added successfully.");
        } else {
            error("An asset with ID \"" + id + "\" already exists. Duplicate IDs are not allowed.");
        }
    }

    // ----- 4. UPDATE -----
    private void updateAsset() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            error("Click an asset in the table (or type its ID) first.");
            return;
        }
        Asset a = list.search(id);
        if (a == null) {
            error("Asset not found. You cannot change the ID of an existing asset.");
            return;
        }
        String name = nameField.getText().trim();
        String ip = ipField.getText().trim();
        String type = String.valueOf(typeBox.getSelectedItem()).trim();

        if (!validate(id, name, ip, type)) return;

        a.name = name;
        a.ipAddress = ip;
        a.deviceType = type;
        a.securityStatus = statusBox.getSelectedItem().toString();

        list.saveToFile(FILE_NAME);
        refreshTable();
        message("Asset updated successfully.");
    }

    // ----- 5. DELETE -----
    private void deleteAsset() {
        String id = idField.getText().trim();
        if (id.isEmpty()) {
            error("Click an asset in the table (or type its ID) first.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Delete asset \"" + id + "\" permanently?", "CONFIRM DELETE",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;

        if (list.deleteAsset(id)) {
            list.saveToFile(FILE_NAME);
            refreshTable();
            clearForm();
            message("Asset deleted successfully.");
        } else {
            error("Asset not found.");
        }
    }

    // ----- 3. SEARCH -----
    private void searchAsset() {
        String id = searchField.getText().trim();
        if (id.isEmpty()) {
            error("Please type an Asset ID to search.");
            return;
        }
        Asset found = list.search(id);
        if (found == null) {
            error("Asset not found.");
            return;
        }
        showOnlyRisk = false;
        refreshTable();
        for (int r = 0; r < model.getRowCount(); r++) {          // highlight the found row
            if (model.getValueAt(r, 0).toString().equalsIgnoreCase(found.id)) {
                table.setRowSelectionInterval(r, r);
                table.scrollRectToVisible(table.getCellRect(r, 0, true));
                break;
            }
        }
    }

    // ----- 2 and 6. DISPLAY (traverse the list and fill the table) -----
    private void refreshTable() {
        model.setRowCount(0);
        int total = 0, secure = 0, risk = 0, review = 0;

        Asset current = list.getHead();
        while (current != null) {                       // traversal
            total++;
            if (current.securityStatus.equals("Secure")) secure++;
            else if (current.securityStatus.equals("At Risk")) risk++;
            else review++;

            if (!showOnlyRisk || current.securityStatus.equals("At Risk")) {
                model.addRow(new Object[]{current.id, current.name, current.ipAddress,
                        current.deviceType, current.securityStatus});
            }
            current = current.next;
        }
        infoLabel.setText("<html>[MODE: " + (showOnlyRisk ? "AT RISK ONLY" : "ALL ASSETS") + "] &nbsp; "
                + "TOTAL: " + total
                + " &nbsp; <span style='color:#00ff41'>SECURE: " + secure + "</span>"
                + " &nbsp; <span style='color:#ff3b3b'>AT RISK: " + risk + "</span>"
                + " &nbsp; <span style='color:#ffb000'>UNDER REVIEW: " + review + "</span></html>");
    }

    // =====================================================================
    // HELPERS
    // =====================================================================
    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        ipField.setText("");
        typeBox.setSelectedIndex(0);
        statusBox.setSelectedIndex(0);
        table.clearSelection();
    }

    private boolean validate(String id, String name, String ip, String type) {
        if (id.isEmpty() || name.isEmpty() || ip.isEmpty() || type.isEmpty()) {
            error("Please fill in all fields.");
            return false;
        }
        if (id.contains("|") || name.contains("|") || type.contains("|")) {
            error("The character | is not allowed.");
            return false;
        }
        if (!isValidIp(ip)) {
            error("Invalid IP address. Example of a valid one: 192.168.1.10");
            return false;
        }
        return true;
    }

    // Checks the IP looks like a.b.c.d with each part from 0 to 255
    private boolean isValidIp(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;
        for (String p : parts) {
            try {
                int n = Integer.parseInt(p);
                if (n < 0 || n > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, "[ OK ]  " + text, "SUCCESS", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String text) {
        JOptionPane.showMessageDialog(this, "[ ERROR ]  " + text, "ERROR", JOptionPane.ERROR_MESSAGE);
    }

    private void updateTitle() {
        titleLabel.setText("root@inventory:~$ ASSET_INVENTORY" + (cursorOn ? "_" : " "));
    }

    // ---------------- styling helpers ----------------
    // keeps a panel at its natural height and left-aligned inside the left column
    private void fixHeight(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
    }

    // puts a small label above an input and keeps rows compact
    private void addRow(JPanel form, String text, JComponent field) {
        JLabel l = label(text);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        form.add(l);
        form.add(Box.createVerticalStrut(2));
        form.add(field);
        form.add(Box.createVerticalStrut(6));
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(mono(Font.PLAIN, 12));
        l.setForeground(CYAN);
        return l;
    }

    private Border titled(String title, Color color) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(DIM, 1), title,
                TitledBorder.LEFT, TitledBorder.TOP, mono(Font.BOLD, 12), color);
    }

    private JTextField styleField(JTextField f) {
        f.setBackground(FIELD);
        f.setForeground(GREEN);
        f.setCaretColor(GREEN);
        f.setFont(mono(Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DIM, 1),
                BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        return f;
    }

    private void styleCombo(JComboBox<String> box) {
        box.setBackground(FIELD);
        box.setForeground(GREEN);
        box.setFont(mono(Font.PLAIN, 14));
        box.setBorder(BorderFactory.createLineBorder(DIM, 1));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foc) {
                super.getListCellRendererComponent(l, v, i, sel, foc);
                setBackground(sel ? SELECT : FIELD);
                setForeground(sel ? Color.WHITE : GREEN);
                setFont(mono(Font.PLAIN, 14));
                setBorder(BorderFactory.createEmptyBorder(3, 6, 3, 6));
                return this;
            }
        });
        if (box.isEditable()) {
            Component ed = box.getEditor().getEditorComponent();
            ed.setBackground(FIELD);
            ed.setForeground(GREEN);
            if (ed instanceof JTextField) {
                ((JTextField) ed).setCaretColor(GREEN);
                ((JTextField) ed).setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            }
        }
    }

    // A dark button with a glowing colored border; lights up on mouse hover
    private JButton neonButton(String text, Color color) {
        JButton b = new JButton(text);
        Color normal = PANEL;
        Color hover = new Color(color.getRed() / 4, color.getGreen() / 4, color.getBlue() / 4);
        b.setBackground(normal);
        b.setForeground(color);
        b.setFont(mono(Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1),
                BorderFactory.createEmptyBorder(7, 8, 7, 8)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(normal); }
        });
        return b;
    }

    // ---------------- table renderers ----------------

    // Normal cells: dark rows with slight striping
    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setFont(mono(Font.PLAIN, 14));
            if (selected) {
                setBackground(SELECT);
                setForeground(Color.WHITE);
            } else {
                setBackground(row % 2 == 0 ? FIELD : new Color(9, 17, 12));
                setForeground(GREEN);
            }
            return this;
        }
    }

    // Status column: colored text  ● SECURE / ● AT RISK / ● UNDER REVIEW
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, selected, false, row, col);
            String s = String.valueOf(value);
            setText("\u25CF " + s.toUpperCase());          // the model keeps the original text
            setHorizontalAlignment(CENTER);
            setFont(mono(Font.BOLD, 13));
            setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            setBackground(selected ? SELECT : (row % 2 == 0 ? FIELD : new Color(9, 17, 12)));
            if (s.equals("Secure"))        setForeground(GREEN);
            else if (s.equals("At Risk"))  setForeground(RED);
            else                           setForeground(AMBER);
            return this;
        }
    }

    // Table header: dark with cyan text and a green bottom line
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                       boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, value, false, false, row, col);
            setBackground(new Color(10, 30, 18));
            setForeground(CYAN);
            setFont(mono(Font.BOLD, 13));
            setHorizontalAlignment(LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, GREEN),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
            return this;
        }
    }

    // Dark colors for popup windows (message boxes), scrollbars, tooltips
    static void applyTheme() {
        UIManager.put("OptionPane.background", PANEL);
        UIManager.put("OptionPane.messageForeground", GREEN);
        UIManager.put("OptionPane.messageFont", mono(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", mono(Font.BOLD, 13));
        UIManager.put("Panel.background", PANEL);
        UIManager.put("Panel.foreground", GREEN);
        UIManager.put("Label.foreground", GREEN);
        UIManager.put("Button.background", PANEL);
        UIManager.put("Button.foreground", GREEN);
        UIManager.put("Button.select", new Color(0, 60, 25));
        UIManager.put("Button.focus", PANEL);
        UIManager.put("ScrollBar.background", BG);
        UIManager.put("ScrollBar.track", BG);
        UIManager.put("ScrollBar.thumb", new Color(0, 90, 35));
        UIManager.put("ScrollBar.thumbShadow", DIM);
        UIManager.put("ScrollBar.thumbHighlight", DIM);
        UIManager.put("ScrollBar.thumbDarkShadow", BG);
        UIManager.put("ScrollBar.darkShadow", BG);
        UIManager.put("ScrollBar.highlight", BG);
        UIManager.put("ScrollBar.shadow", BG);
        UIManager.put("ComboBox.buttonBackground", PANEL);
        UIManager.put("ComboBox.buttonShadow", DIM);
        UIManager.put("ComboBox.buttonDarkShadow", GREEN);
        UIManager.put("ComboBox.buttonHighlight", DIM);
        UIManager.put("ComboBox.selectionBackground", SELECT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("ToolTip.background", PANEL);
        UIManager.put("ToolTip.foreground", GREEN);
    }

    // =====================================================================
    // START THE PROGRAM (run THIS file for the GUI version)
    // =====================================================================
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            // ignore: default look is fine
        }
        applyTheme();
        SwingUtilities.invokeLater(() -> new AssetGUI().setVisible(true));
    }
}
