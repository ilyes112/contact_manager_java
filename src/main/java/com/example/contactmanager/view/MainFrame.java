
package com.example.contactmanager.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTable contactTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;

    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton refreshButton;

    public MainFrame() {

        setTitle("Contact Manager");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(20, 20));
        getContentPane().setBackground(new Color(245, 246, 250));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(245, 246, 250));
        header.setBorder(BorderFactory.createEmptyBorder(25, 25, 10, 25));

        JLabel title = new JLabel("Contact Manager");
        title.setFont(new Font("Arial", Font.BOLD, 26));

        JLabel subtitle = new JLabel("Manage your contacts");
        subtitle.setForeground(Color.GRAY);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(new Color(245, 246, 250));
        titlePanel.add(title);
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        // MAIN PANEL
        JPanel mainPanel = new JPanel(new BorderLayout(10, 20));
        mainPanel.setBackground(new Color(245, 246, 250));
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(0, 25, 20, 25)
        );

        // TOOLBAR
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(new Color(245, 246, 250));

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(250, 38));
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField.setToolTipText("Search contacts");

        refreshButton = new JButton("Refresh");

        addButton = new JButton("+ Add Contact");
        addButton.setBackground(new Color(37, 99, 235));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);

        JPanel toolbarRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        toolbarRight.setBackground(new Color(245, 246, 250));
        toolbarRight.add(refreshButton);
        toolbarRight.add(addButton);

        toolbar.add(searchField, BorderLayout.WEST);
        toolbar.add(toolbarRight, BorderLayout.EAST);

        // CONTACT TABLE
        String[] columns = {
                "First Name",
                "Last Name",
                "Phone Number"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        contactTable = new JTable(tableModel);
        contactTable.setRowHeight(35);
        contactTable.setFont(new Font("Arial", Font.PLAIN, 14));
        contactTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        contactTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        contactTable.setShowGrid(false);
        contactTable.setIntercellSpacing(new Dimension(0, 0));

        JScrollPane scrollPane = new JScrollPane(contactTable);
        scrollPane.setBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220))
        );

        // ACTION BUTTONS
        updateButton = new JButton("Update Phone");
        deleteButton = new JButton("Delete");

        deleteButton.setForeground(new Color(220, 38, 38));

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 0)
        );

        actions.setBackground(new Color(245, 246, 250));
        actions.add(updateButton);
        actions.add(deleteButton);

        // ASSEMBLE
        mainPanel.add(toolbar, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(actions, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);
    }

    // GETTERS FOR CONTROLLER

    public JTable getContactTable() {
        return contactTable;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    public JTextField getSearchField() {
        return searchField;
    }

    public JButton getAddButton() {
        return addButton;
    }

    public JButton getUpdateButton() {
        return updateButton;
    }

    public JButton getDeleteButton() {
        return deleteButton;
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }
}
