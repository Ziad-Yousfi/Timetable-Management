package ui;

import entities.Group;
import entities.Professor;
import entities.Session;
import service.GroupService;
import service.ProfessorService;
import service.SessionService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

// Swing panel to manage sessions manually
// Allows adding a session with conflict and hour limit detection
public class SessionPanel extends JPanel {

    private SessionService sessionService;
    private ProfessorService professorService;
    private GroupService groupService;

    // Dropdown lists for the form
    private JComboBox<String>      comboDay       = new JComboBox<String>(SessionService.DAYS);
    private JComboBox<String>      comboSlot      = new JComboBox<String>();
    private JComboBox<Professor>   comboProfessor = new JComboBox<Professor>();
    // The subject list depends on the selected professor
    private JComboBox<String>      comboSubject   = new JComboBox<String>();
    private JComboBox<Group>       comboGroup     = new JComboBox<Group>();

    private DefaultTableModel tableModel;
    private JTable table;

    // Constructor: receives shared services
    public SessionPanel(ProfessorService professorService, GroupService groupService, SessionService sessionService) {
        this.sessionService    = sessionService;
        this.professorService = professorService;
        this.groupService    = groupService;

        setLayout(new BorderLayout(5, 5));

        // Fill time slots
        for (String[] c : SessionService.TIMESLOTS) {
            comboSlot.addItem(c[0] + " - " + c[1]);
        }

        // --- Form ---
        JPanel formPanel = new JPanel(new GridLayout(3, 4, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("New Session"));

        formPanel.add(new JLabel("Day:"));
        formPanel.add(comboDay);
        formPanel.add(new JLabel("Time Slot:"));
        formPanel.add(comboSlot);

        formPanel.add(new JLabel("Professor:"));
        formPanel.add(comboProfessor);
        formPanel.add(new JLabel("Subject:"));
        formPanel.add(comboSubject);

        formPanel.add(new JLabel("Group:"));
        formPanel.add(comboGroup);

        JButton btnAdd    = new JButton("Add Session");
        JButton btnDelete = new JButton("Delete");
        JButton btnRefresh = new JButton("Refresh Lists");
        formPanel.add(btnAdd);
        formPanel.add(btnDelete);

        add(formPanel, BorderLayout.NORTH);

        // Refresh button at the bottom of the form
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(btnRefresh);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Sessions Table ---
        String[] columns = {"ID", "Day", "Start", "End", "Subject", "Professor", "Group"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // --- Actions ---
        btnAdd.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { actionAdd(); }
        });

        btnDelete.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { actionDelete(); }
        });

        btnRefresh.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { refreshCombos(); }
        });

        // Update available subjects when changing professor
        comboProfessor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                updateSubjects();
            }
        });

        // Initial load
        refreshCombos();
        refreshTable();
    }

    // Updates the subject list based on the chosen professor
    private void updateSubjects() {
        comboSubject.removeAllItems();
        Professor prof = (Professor) comboProfessor.getSelectedItem();
        if (prof != null) {
            for (String m : prof.getSubjects()) {
                comboSubject.addItem(m);
            }
        }
    }

    // Adds a session from the form
    private void actionAdd() {
        int slotIndex = comboSlot.getSelectedIndex();
        if (slotIndex < 0) return;

        String day       = (String) comboDay.getSelectedItem();
        String startTime = SessionService.TIMESLOTS[slotIndex][0];
        String endTime   = SessionService.TIMESLOTS[slotIndex][1];
        Professor prof   = (Professor) comboProfessor.getSelectedItem();
        String subject   = (String) comboSubject.getSelectedItem();
        Group group      = (Group) comboGroup.getSelectedItem();

        if (prof == null || group == null) {
            JOptionPane.showMessageDialog(this, "Add at least one professor and one group first.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (subject == null || subject.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "The professor must have at least one dedicated subject.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            sessionService.add(day, startTime, endTime, subject.trim(), prof, group);
            refreshTable();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error / Conflict", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Deletes the selected session in the table
    private void actionDelete() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a session.", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        sessionService.delete(id);
        refreshTable();
    }

    // Reloads JComboBoxes with current profs and groups
    public void refreshCombos() {
        // Temporarily disable prof action listener to avoid errors
        ActionListener[] listeners = comboProfessor.getActionListeners();
        for (ActionListener l : listeners) {
            comboProfessor.removeActionListener(l);
        }

        comboProfessor.removeAllItems();
        for (Professor p : professorService.listAll()) {
            comboProfessor.addItem(p);
        }

        comboGroup.removeAllItems();
        for (Group g : groupService.listAll()) {
            comboGroup.addItem(g);
        }

        for (ActionListener l : listeners) {
            comboProfessor.addActionListener(l);
        }

        updateSubjects();
    }

    // Reloads the sessions table
    public void refreshTable() {
        tableModel.setRowCount(0);
        for (Session s : sessionService.listAll()) {
            Object[] row = {
                s.getId(),
                s.getDay(),
                s.getStartTime(),
                s.getEndTime(),
                s.getSubject(),
                s.getProfessor().toString(),
                s.getGroup().toString()
            };
            tableModel.addRow(row);
        }
    }

    // Exposes the session service for TimetablePanel
    public SessionService getSessionService() {
        return sessionService;
    }
}
