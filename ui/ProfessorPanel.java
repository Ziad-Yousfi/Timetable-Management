package ui;

import entities.Professor;
import service.ProfessorService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// Swing panel to manage professors
// Form: Last Name, First Name, Max h/week, Subjects (comma separated)
public class ProfessorPanel extends JPanel {

    private ProfessorService service = new ProfessorService();

    private JTextField fieldLastName  = new JTextField(10);
    private JTextField fieldFirstName = new JTextField(10);
    private JTextField fieldMaxHours  = new JTextField(4);
    // Subjects entered in CSV: "Java,Algorithms,Python"
    private JTextField fieldSubjects  = new JTextField(25);

    private DefaultTableModel tableModel;
    private JTable table;

    public ProfessorPanel() {
        setLayout(new BorderLayout(5, 5));

        // --- Form (2 rows via GridLayout) ---
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add a Professor"));

        formPanel.add(new JLabel("Last Name:"));
        formPanel.add(fieldLastName);
        formPanel.add(new JLabel("First Name:"));
        formPanel.add(fieldFirstName);

        formPanel.add(new JLabel("Max h/week:"));
        fieldMaxHours.setText("20");
        formPanel.add(fieldMaxHours);
        formPanel.add(new JLabel("Subjects (comma):"));
        formPanel.add(fieldSubjects);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd    = new JButton("Add");
        JButton btnDelete = new JButton("Delete");
        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnDelete);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(formPanel, BorderLayout.CENTER);
        northPanel.add(buttonsPanel, BorderLayout.SOUTH);
        add(northPanel, BorderLayout.NORTH);

        // --- Table ---
        // Columns: ID, First Name, Last Name, Max h, Subjects
        String[] columns = {"ID", "First Name", "Last Name", "Max h/week", "Subjects"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Subject column width
        table.getColumnModel().getColumn(4).setPreferredWidth(250);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Actions ---
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { actionAdd(); }
        });

        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { actionDelete(); }
        });

        refreshTable();
    }

    private void actionAdd() {
        String lastName  = fieldLastName.getText();
        String firstName = fieldFirstName.getText();
        String subjects  = fieldSubjects.getText();
        int maxH;
        try {
            maxH = Integer.parseInt(fieldMaxHours.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Hour limit must be an integer.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            service.add(lastName, firstName, maxH, subjects);
            fieldLastName.setText("");
            fieldFirstName.setText("");
            fieldMaxHours.setText("20");
            fieldSubjects.setText("");
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a professor.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        service.delete(id);
        refreshTable();
    }

    // Reload the table (public for MainFrame after injecting test data)
    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Professor> list = service.listAll();
        for (Professor p : list) {
            Object[] row = {
                p.getId(),
                p.getFirstName(),
                p.getLastName(),
                p.getMaxHoursPerWeek() + "h",
                p.getFormattedSubjects()
            };
            tableModel.addRow(row);
        }
    }

    public ProfessorService getService() {
        return service;
    }
}
