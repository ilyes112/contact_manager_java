package com.example.contactmanager.view;

import com.example.contactmanager.model.Contact;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.regex.Pattern;

public class MainFrame extends JFrame {

    // ---------- palette ----------
    private static final Color BG = new Color(0xF1F5F9);
    private static final Color CARD = Color.WHITE;
    private static final Color BORDER = new Color(0xE2E8F0);
    private static final Color TEXT = new Color(0x0F172A);
    private static final Color MUTED = new Color(0x64748B);
    private static final Color PRIMARY = new Color(0x4F46E5);
    private static final Color DANGER = new Color(0xDC2626);
    private static final Color DANGER_BG = new Color(0xFEF2F2);
    private static final Color ROW_ALT = new Color(0xF8FAFC);
    private static final Color SELECTION = new Color(0xEEF2FF);

    private static final Color[][] AVATARS = {
            {new Color(0xE0E7FF), new Color(0x4338CA)},
            {new Color(0xDCFCE7), new Color(0x15803D)},
            {new Color(0xFEF3C7), new Color(0xB45309)},
            {new Color(0xFCE7F3), new Color(0xBE185D)},
            {new Color(0xE0F2FE), new Color(0x0369A1)},
            {new Color(0xFFEDD5), new Color(0xC2410C)}
    };

    private static final String CARD_ADD = "add";
    private static final String CARD_UPDATE = "update";
    private static final String CARD_DELETE = "delete";

    static {
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 13));
    }

    // left side
    private JTable contactTable;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JButton refreshButton;
    private JLabel statusLabel;
    private JLabel headerCount;

    // right side
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private JToggleButton addTab, updateTab, deleteTab;

    // add card
    private JTextField addFirst, addLast, addPhone, addEmail;
    private JTextArea addDescription;
    private JButton addSaveButton, addClearButton;

    // update card
    private JLabel updateAvatar, updateNameLabel, updateCurrentLabel;
    private JTextField updatePhoneField;
    private JButton updateButton;

    // delete card
    private JLabel deleteAvatar, deleteNameLabel, deletePhoneLabel;
    private JButton deleteButton;

    public MainFrame() {
        setTitle("Contact Manager");
        setSize(1180, 700);
        setMinimumSize(new Dimension(980, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(24, 0));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(24, 32, 28, 32));
        body.add(buildLeftPanel(), BorderLayout.CENTER);
        body.add(buildRightPanel(), BorderLayout.EAST);
        root.add(body, BorderLayout.CENTER);

        contactTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onSelectionChanged();
        });
        onSelectionChanged();
    }

    // =====================================================
    // SMALL HELPERS
    // =====================================================
    private static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    private static void aa(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private static String initials(String first, String last) {
        String a = first == null || first.isBlank() ? "" : first.trim().substring(0, 1);
        String b = last == null || last.isBlank() ? "" : last.trim().substring(0, 1);
        String s = (a + b).toUpperCase();
        return s.isEmpty() ? "?" : s;
    }

    private static void styleScrollBar(JScrollPane sp) {
        JScrollBar sb = sp.getVerticalScrollBar();
        sb.setUI(new ThinScrollBarUI());
        sb.setPreferredSize(new Dimension(10, 0));
        sb.setBackground(Color.WHITE);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
    }

    // =====================================================
    // HEADER
    // =====================================================
    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0x1E1B4B),
                        getWidth(), getHeight(), new Color(0x4F46E5)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setOpaque(true);
        header.setBorder(new EmptyBorder(22, 32, 22, 32));

        JComponent logo = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setColor(new Color(255, 255, 255, 45));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Color.WHITE);
                int w = getWidth();
                g2.fillOval(w / 2 - 7, 9, 14, 14);
                g2.fillArc(w / 2 - 14, 28, 28, 28, 0, 180);
                g2.dispose();
            }
        };
        logo.setPreferredSize(new Dimension(48, 48));

        JLabel title = new JLabel("Contact Manager");
        title.setFont(font(Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Manage your contacts");
        subtitle.setFont(font(Font.PLAIN, 13));
        subtitle.setForeground(new Color(199, 210, 254));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(title);
        text.add(subtitle);

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        brand.setOpaque(false);
        brand.add(logo);
        brand.add(text);

        headerCount = new JLabel("0 contacts") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                aa(g2);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        headerCount.setOpaque(false);
        headerCount.setFont(font(Font.BOLD, 12));
        headerCount.setForeground(Color.WHITE);
        headerCount.setBorder(new EmptyBorder(7, 16, 7, 16));

        JPanel east = new JPanel(new GridBagLayout());
        east.setOpaque(false);
        east.add(headerCount);

        header.add(brand, BorderLayout.WEST);
        header.add(east, BorderLayout.EAST);
        return header;
    }

    // =====================================================
    // LEFT: SEARCH + TABLE
    // =====================================================
    private JPanel buildLeftPanel() {
        JPanel left = new JPanel(new BorderLayout(0, 16));
        left.setOpaque(false);

        // toolbar
        searchField = new StyledField("Search by name or phone...", true);
        searchField.setToolTipText("Search by name or phone");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });

        refreshButton = new RoundedButton("Refresh", Color.WHITE, TEXT, true);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(searchField, BorderLayout.CENTER);
        toolbar.add(refreshButton, BorderLayout.EAST);

        // table
        tableModel = new DefaultTableModel(new String[]{"First Name", "Last Name", "Phone Number"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        contactTable = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    boolean noData = getModel().getRowCount() == 0;
                    String t1 = noData ? "No contacts yet" : "No matching contacts";
                    String t2 = noData ? "Use the Add tab to create your first contact"
                            : "Try a different search";
                    Graphics2D g2 = (Graphics2D) g.create();
                    aa(g2);
                    int cy = getHeight() / 2;
                    g2.setFont(font(Font.BOLD, 16));
                    g2.setColor(TEXT);
                    g2.drawString(t1, (getWidth() - g2.getFontMetrics().stringWidth(t1)) / 2, cy);
                    g2.setFont(font(Font.PLAIN, 13));
                    g2.setColor(MUTED);
                    g2.drawString(t2, (getWidth() - g2.getFontMetrics().stringWidth(t2)) / 2, cy + 22);
                    g2.dispose();
                }
            }
        };
        contactTable.setRowHeight(54);
        contactTable.setFont(font(Font.PLAIN, 14));
        contactTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        contactTable.setShowGrid(false);
        contactTable.setIntercellSpacing(new Dimension(0, 0));
        contactTable.setFillsViewportHeight(true);
        contactTable.setSelectionBackground(SELECTION);
        contactTable.setSelectionForeground(TEXT);

        sorter = new TableRowSorter<>(tableModel);
        contactTable.setRowSorter(sorter);

        // header renderer
        contactTable.getTableHeader().setPreferredSize(new Dimension(0, 42));
        contactTable.getTableHeader().setReorderingAllowed(false);
        contactTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setText(v == null ? "" : v.toString().toUpperCase());
                setFont(font(Font.BOLD, 11));
                setForeground(MUTED);
                setBackground(ROW_ALT);
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER),
                        new EmptyBorder(0, col == 0 ? 60 : 16, 0, 16)));
                return this;
            }
        });

        // cell renderer (avatar in first column)
        contactTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setFont(font(Font.PLAIN, 14));
                setForeground(col == 2 ? new Color(0x475569) : TEXT);
                setBackground(sel ? SELECTION : (row % 2 == 0 ? Color.WHITE : ROW_ALT));
                setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, new Color(0xF1F5F9)),
                        new EmptyBorder(0, 16, 0, 16)));
                if (col == 0) {
                    String f = String.valueOf(v);
                    String l = String.valueOf(t.getValueAt(row, 1));
                    setIcon(new AvatarIcon(initials(f, l), 32, f + l));
                    setIconTextGap(12);
                } else {
                    setIcon(null);
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(contactTable);
        styleScrollBar(scroll);

        // footer
        statusLabel = new JLabel("0 contacts");
        statusLabel.setForeground(MUTED);
        statusLabel.setFont(font(Font.PLAIN, 12));
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, BORDER),
                new EmptyBorder(10, 16, 10, 16)));
        footer.add(statusLabel, BorderLayout.WEST);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 16, CARD, BORDER);
        tableCard.add(scroll, BorderLayout.CENTER);
        tableCard.add(footer, BorderLayout.SOUTH);

        left.add(toolbar, BorderLayout.NORTH);
        left.add(tableCard, BorderLayout.CENTER);
        return left;
    }

    // =====================================================
    // RIGHT: TABS + CARDS
    // =====================================================
    private JPanel buildRightPanel() {
        RoundedPanel right = new RoundedPanel(new BorderLayout(), 16, CARD, BORDER);
        right.setPreferredSize(new Dimension(390, 0));

        addTab = new TabButton("Add", PRIMARY);
        updateTab = new TabButton("Update", PRIMARY);
        deleteTab = new TabButton("Delete", DANGER);

        ButtonGroup group = new ButtonGroup();
        group.add(addTab);
        group.add(updateTab);
        group.add(deleteTab);

        addTab.addActionListener(e -> showCard(CARD_ADD));
        updateTab.addActionListener(e -> showCard(CARD_UPDATE));
        deleteTab.addActionListener(e -> showCard(CARD_DELETE));

        RoundedPanel tabBar = new RoundedPanel(new GridLayout(1, 3, 4, 0), 12, BG, BG);
        tabBar.setBorder(new EmptyBorder(4, 4, 4, 4));
        tabBar.add(addTab);
        tabBar.add(updateTab);
        tabBar.add(deleteTab);

        JPanel tabWrap = new JPanel(new BorderLayout());
        tabWrap.setOpaque(false);
        tabWrap.setBorder(new EmptyBorder(16, 16, 0, 16));
        tabWrap.add(tabBar, BorderLayout.CENTER);

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.add(buildAddCard(), CARD_ADD);
        cardPanel.add(buildUpdateCard(), CARD_UPDATE);
        cardPanel.add(buildDeleteCard(), CARD_DELETE);

        right.add(tabWrap, BorderLayout.NORTH);
        right.add(cardPanel, BorderLayout.CENTER);

        showCard(CARD_ADD);
        return right;
    }

    private JPanel buildAddCard() {
        addFirst = new StyledField("e.g. John", false);
        addLast = new StyledField("e.g. Smith", false);
        addPhone = new StyledField("e.g. 0555 12 34 56", false);
        addEmail = new StyledField("name@example.com", false);

        addDescription = new JTextArea(4, 20);
        addDescription.setLineWrap(true);
        addDescription.setWrapStyleWord(true);
        addDescription.setFont(font(Font.PLAIN, 14));
        addDescription.setForeground(TEXT);
        addDescription.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane descScroll = new JScrollPane(addDescription);
        styleScrollBar(descScroll);
        RoundedPanel descBox = new RoundedPanel(new BorderLayout(), 10, Color.WHITE, BORDER);
        descBox.add(descScroll, BorderLayout.CENTER);

        JPanel form = newForm("New contact", "Fill in the details below");
        int row = 2;
        row = addField(form, row, "First name *", addFirst);
        row = addField(form, row, "Last name *", addLast);
        row = addField(form, row, "Phone *", addPhone);
        row = addField(form, row, "Email", addEmail);
        row = addField(form, row, "Description", descBox);

        addSaveButton = new RoundedButton("Save Contact", PRIMARY, Color.WHITE, false);
        addClearButton = new RoundedButton("Clear", Color.WHITE, TEXT, true);
        addClearButton.addActionListener(e -> clearAddForm());

        JPanel buttons = new JPanel(new GridLayout(1, 2, 10, 0));
        buttons.setOpaque(false);
        buttons.add(addClearButton);
        buttons.add(addSaveButton);

        addBottom(form, row, buttons);
        return form;
    }

    private JPanel buildUpdateCard() {
        updateAvatar = new JLabel(new AvatarIcon("?", 44, "?"));
        updateNameLabel = new JLabel("-");
        updateCurrentLabel = new JLabel("-");
        updatePhoneField = new StyledField("New phone number", false);

        JPanel form = newForm("Update phone", "Change the phone of the selected contact");
        int row = 2;
        row = addField(form, row, "Selected contact",
                contactBox(updateAvatar, updateNameLabel, updateCurrentLabel, ROW_ALT, BORDER));
        row = addField(form, row, "New phone number *", updatePhoneField);

        updateButton = new RoundedButton("Update Phone", PRIMARY, Color.WHITE, false);
        addBottom(form, row, updateButton);
        return form;
    }

    private JPanel buildDeleteCard() {
        deleteAvatar = new JLabel(new AvatarIcon("?", 44, "?"));
        deleteNameLabel = new JLabel("-");
        deletePhoneLabel = new JLabel("-");

        JLabel warningText = new JLabel(
                "<html><div style='width:240px'>This will permanently remove the contact. "
                        + "This action cannot be undone.</div></html>");
        warningText.setFont(font(Font.PLAIN, 13));
        warningText.setForeground(new Color(0x991B1B));
        RoundedPanel warning = new RoundedPanel(new BorderLayout(), 12, DANGER_BG, new Color(0xFECACA));
        warning.setBorder(new EmptyBorder(12, 14, 12, 14));
        warning.add(warningText, BorderLayout.CENTER);

        JPanel form = newForm("Delete contact", "Remove the selected contact");
        int row = 2;
        row = addField(form, row, "Selected contact",
                contactBox(deleteAvatar, deleteNameLabel, deletePhoneLabel, ROW_ALT, BORDER));
        row = addField(form, row, "", warning);

        deleteButton = new RoundedButton("Delete Contact", DANGER, Color.WHITE, false);
        addBottom(form, row, deleteButton);
        return form;
    }

    // =====================================================
    // FORM HELPERS
    // =====================================================
    private JPanel newForm(String titleText, String subtitleText) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel t = new JLabel(titleText);
        t.setFont(font(Font.BOLD, 19));
        t.setForeground(TEXT);
        JLabel s = new JLabel(subtitleText);
        s.setFont(font(Font.PLAIN, 13));
        s.setForeground(MUTED);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.anchor = GridBagConstraints.WEST;
        g.gridy = 0;
        g.insets = new Insets(0, 0, 2, 0);
        p.add(t, g);
        g.gridy = 1;
        g.insets = new Insets(0, 0, 18, 0);
        p.add(s, g);
        return p;
    }

    private int addField(JPanel p, int row, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        if (!label.isEmpty()) {
            JLabel l = new JLabel(label);
            l.setForeground(new Color(0x475569));
            l.setFont(font(Font.BOLD, 12));
            g.gridy = row++;
            g.insets = new Insets(0, 0, 5, 0);
            p.add(l, g);
        }
        g.gridy = row++;
        g.insets = new Insets(0, 0, 14, 0);
        p.add(field, g);
        return row;
    }

    /** Pushes everything up and puts the button(s) at the bottom. */
    private void addBottom(JPanel p, int row, JComponent bottom) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row;
        g.weighty = 1;
        g.fill = GridBagConstraints.BOTH;
        p.add(Box.createVerticalGlue(), g);

        g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = row + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        p.add(bottom, g);
    }

    private RoundedPanel contactBox(JLabel avatar, JLabel name, JLabel phone, Color fill, Color line) {
        name.setFont(font(Font.BOLD, 15));
        name.setForeground(TEXT);
        phone.setFont(font(Font.PLAIN, 13));
        phone.setForeground(MUTED);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(name);
        text.add(phone);

        RoundedPanel box = new RoundedPanel(new BorderLayout(12, 0), 12, fill, line);
        box.setBorder(new EmptyBorder(12, 12, 12, 12));
        box.add(avatar, BorderLayout.WEST);
        box.add(text, BorderLayout.CENTER);
        return box;
    }

    // =====================================================
    // BEHAVIOUR
    // =====================================================
    public void showCard(String name) {
        cardLayout.show(cardPanel, name);
        switch (name) {
            case CARD_ADD -> addTab.setSelected(true);
            case CARD_UPDATE -> updateTab.setSelected(true);
            case CARD_DELETE -> deleteTab.setSelected(true);
        }
    }

    private void onSelectionChanged() {
        String phone = getSelectedPhone();
        boolean has = phone != null;

        updateButton.setEnabled(has);
        deleteButton.setEnabled(has);
        updatePhoneField.setEnabled(has);

        if (has) {
            int m = contactTable.convertRowIndexToModel(contactTable.getSelectedRow());
            String first = String.valueOf(tableModel.getValueAt(m, 0));
            String last = String.valueOf(tableModel.getValueAt(m, 1));
            String name = first + " " + last;
            AvatarIcon icon = new AvatarIcon(initials(first, last), 44, first + last);

            updateAvatar.setIcon(icon);
            updateNameLabel.setText(name);
            updateCurrentLabel.setText(phone);
            updatePhoneField.setText(phone);

            deleteAvatar.setIcon(icon);
            deleteNameLabel.setText(name);
            deletePhoneLabel.setText(phone);
        } else {
            AvatarIcon none = new AvatarIcon("?", 44, "?");
            String hint = "Select a contact";
            updateAvatar.setIcon(none);
            updateNameLabel.setText(hint);
            updateCurrentLabel.setText("from the list");
            updatePhoneField.setText("");

            deleteAvatar.setIcon(none);
            deleteNameLabel.setText(hint);
            deletePhoneLabel.setText("from the list");
        }
    }

    private void applyFilter() {
        String text = searchField.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(text)));
        updateStatus();
    }

    private void updateStatus() {
        int shown = contactTable.getRowCount();
        int total = tableModel.getRowCount();
        String all = total + " contact" + (total == 1 ? "" : "s");
        statusLabel.setText(shown == total ? all : "Showing " + shown + " of " + total + " contacts");
        headerCount.setText(all);
    }

    // =====================================================
    // PUBLIC API FOR THE CONTROLLER (unchanged)
    // =====================================================
    public void setContacts(List<Contact> contacts) {
        tableModel.setRowCount(0);
        for (Contact c : contacts) {
            tableModel.addRow(new Object[]{c.getFirstName(), c.getLastName(), c.getPhoneNumber()});
        }
        updateStatus();
        onSelectionChanged();
    }

    public String getSelectedPhone() {
        int r = contactTable.getSelectedRow();
        if (r == -1) return null;
        return (String) tableModel.getValueAt(contactTable.convertRowIndexToModel(r), 2);
    }

    public String getSelectedName() {
        int r = contactTable.getSelectedRow();
        if (r == -1) return null;
        int m = contactTable.convertRowIndexToModel(r);
        return tableModel.getValueAt(m, 0) + " " + tableModel.getValueAt(m, 1);
    }

    /** Reads the Add form. Returns null (and shows a message) if required fields are empty. */
    public Contact getNewContact() {
        if (addFirst.getText().isBlank() || addLast.getText().isBlank() || addPhone.getText().isBlank()) {
            showError("First name, last name and phone are required.");
            return null;
        }
        Contact c = new Contact(addFirst.getText().trim(),
                addLast.getText().trim(),
                addPhone.getText().trim());
        c.setEmail(addEmail.getText().trim());
        c.setDescription(addDescription.getText().trim());
        return c;
    }

    public String getNewPhoneValue() {
        return updatePhoneField.getText().trim();
    }

    public void clearAddForm() {
        addFirst.setText("");
        addLast.setText("");
        addPhone.setText("");
        addEmail.setText("");
        addDescription.setText("");
        addFirst.requestFocusInWindow();
    }

    public boolean confirmDelete(String name) {
        return JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\"?", "Confirm delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    // getters
    public JTable getContactTable() { return contactTable; }
    public DefaultTableModel getTableModel() { return tableModel; }
    public JTextField getSearchField() { return searchField; }
    public JButton getRefreshButton() { return refreshButton; }
    public JButton getAddButton() { return addSaveButton; }
    public JButton getUpdateButton() { return updateButton; }
    public JButton getDeleteButton() { return deleteButton; }

    // =====================================================
    // CUSTOM COMPONENTS
    // =====================================================

    /** Panel with rounded corners, a fill and a 1px border. Children are clipped to the shape. */
    private static class RoundedPanel extends JPanel {
        private final int arc;
        private final Color fill, line;

        RoundedPanel(LayoutManager lm, int arc, Color fill, Color line) {
            super(lm);
            this.arc = arc;
            this.fill = fill;
            this.line = line;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.dispose();
        }

        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
            super.paintChildren(g2);
            g2.dispose();

            Graphics2D b = (Graphics2D) g.create();
            aa(b);
            b.setColor(line);
            b.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            b.dispose();
        }
    }

    /** Rounded button with hover / pressed / disabled states. */
    private static class RoundedButton extends JButton {
        private final Color bg, fg;
        private final boolean outlined;

        RoundedButton(String text, Color bg, Color fg, boolean outlined) {
            super(text);
            this.bg = bg;
            this.fg = fg;
            this.outlined = outlined;
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 20, 11, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            ButtonModel m = getModel();

            Color fill;
            if (!isEnabled()) {
                fill = outlined ? ROW_ALT : new Color(0xCBD5E1);
            } else if (m.isPressed()) {
                fill = outlined ? new Color(0xE2E8F0) : bg.darker().darker();
            } else if (m.isRollover()) {
                fill = outlined ? new Color(0xF1F5F9) : bg.darker();
            } else {
                fill = bg;
            }

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (outlined) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }

            Color textColor = isEnabled() ? fg : (outlined ? new Color(0x94A3B8) : Color.WHITE);
            g2.setColor(textColor);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    /** Segmented-control style tab. */
    private static class TabButton extends JToggleButton {
        private final Color accent;

        TabButton(String text, Color accent) {
            super(text);
            this.accent = accent;
            setFont(font(Font.BOLD, 13));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 10, 9, 10));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            if (isSelected()) {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.setColor(isSelected() ? accent : (getModel().isRollover() ? TEXT : MUTED));
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(getText(), x, y);
            g2.dispose();
        }
    }

    /** Rounded text field with placeholder, focus ring and optional search icon. */
    private static class StyledField extends JTextField {
        private final String placeholder;
        private final boolean search;

        StyledField(String placeholder, boolean search) {
            this.placeholder = placeholder;
            this.search = search;
            setFont(font(Font.PLAIN, 14));
            setForeground(TEXT);
            setCaretColor(PRIMARY);
            setDisabledTextColor(MUTED);
            setOpaque(false);
            setBorder(new EmptyBorder(0, search ? 38 : 12, 0, 12));
            setPreferredSize(new Dimension(100, 42));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            int w = getWidth(), h = getHeight();

            g2.setColor(isEnabled() ? Color.WHITE : ROW_ALT);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);

            boolean focus = isFocusOwner();
            g2.setColor(focus ? PRIMARY : BORDER);
            g2.setStroke(new BasicStroke(focus ? 2f : 1f));
            if (focus) g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
            else g2.drawRoundRect(0, 0, w - 1, h - 1, 10, 10);

            if (search) {
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(MUTED);
                g2.drawOval(14, h / 2 - 7, 10, 10);
                g2.drawLine(22, h / 2 + 1, 26, h / 2 + 6);
            }
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null && isEnabled()) {
                Graphics2D p = (Graphics2D) g.create();
                aa(p);
                p.setFont(getFont());
                p.setColor(new Color(0x94A3B8));
                FontMetrics fm = p.getFontMetrics();
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                p.drawString(placeholder, getInsets().left, y);
                p.dispose();
            }
        }
    }

    /** Round avatar with initials. */
    private static class AvatarIcon implements Icon {
        private final String initials;
        private final int size;
        private final Color bg, fg;

        AvatarIcon(String initials, int size, String seed) {
            this.initials = initials;
            this.size = size;
            Color[] pair = AVATARS[Math.floorMod(seed.hashCode(), AVATARS.length)];
            this.bg = pair[0];
            this.fg = pair[1];
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(bg);
            g2.fillOval(x, y, size, size);
            g2.setColor(fg);
            g2.setFont(font(Font.BOLD, Math.round(size * 0.38f)));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (size - fm.stringWidth(initials)) / 2;
            int ty = y + (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(initials, tx, ty);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    /** Slim modern scrollbar. */
    private static class ThinScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xCBD5E1);
            trackColor = Color.WHITE;
        }

        @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        private JButton zeroButton() {
            JButton b = new JButton();
            Dimension d = new Dimension(0, 0);
            b.setPreferredSize(d);
            b.setMinimumSize(d);
            b.setMaximumSize(d);
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) { }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            aa(g2);
            g2.setColor(isThumbRollover() ? new Color(0x94A3B8) : thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }
}