package ui;

import entities.Group;
import service.GroupService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// Swing panel to manage groups (Add / Delete / List)
public class GroupPanel extends JPanel {

    // Service containing business logic for groups
    private GroupService service = new GroupService();

    // Group name input field
    private JTextField fieldName = new JTextField(15);

    // Display table
    private DefaultTableModel tableModel;
    private JTable table;

    public GroupPanel() {
        setLayout(new BorderLayout(5, 5));

        // --- Form Zone ---
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        formPanel.add(new JLabel("Group Name:"));
        formPanel.add(fieldName);

        JButton btnAdd = new JButton("Add");
        formPanel.add(btnAdd);

        JButton btnDelete = new JButton("Delete");
        formPanel.add(btnDelete);

        add(formPanel, BorderLayout.NORTH);

        // --- Table Zone ---
        String[] columns = {"ID", "Name"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Actions ---
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionAdd();
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionDelete();
            }
        });

        refreshTable();
    }

    // Adds a group from the form
    private void actionAdd() {
        String name = fieldName.getText();
        try {
            service.add(name);
            fieldName.setText("");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Deletes the selected group in the table
    private void actionDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a group.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        service.delete(id);
        refreshTable();
    }

    // Reloads the table from the in-memory list (public for MainFrame)
    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Group> list = service.listAll();
        for (Group g : list) {
            Object[] row = {g.getId(), g.getName()};
            tableModel.addRow(row);
        }
    }

    // Exposes the service for other panels (SessionPanel, TimetablePanel)
    public GroupService getService() {
        return service;
    }
}
