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

// "Timetable" Panel: 2D grid display by group + automatic generation
public class TimetablePanel extends JPanel {

    private SessionService    sessionService;
    private ProfessorService professorService;
    private GroupService    groupService;

    // Group choice to display its specific timetable
    private JComboBox<Group> comboGroup;

    private DefaultTableModel tableModel;
    private JTable table;

    // Information panel on scheduled hours per professor
    private JTextArea infoHoursArea;

    public TimetablePanel(ProfessorService professorService, GroupService groupService, SessionService sessionService) {
        this.sessionService     = sessionService;
        this.professorService = professorService;
        this.groupService     = groupService;

        setLayout(new BorderLayout(5, 5));

        // =====================================================================
        // TOP ZONE: Automatic generation + Group selection
        // =====================================================================
        JPanel topPanel = new JPanel(new BorderLayout());

        // --- Automatic generation button ---
        JPanel generatePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        generatePanel.setBorder(BorderFactory.createTitledBorder("Automatic Generation"));

        JButton btnGenerate = new JButton("Generate Timetable");
        generatePanel.add(btnGenerate);
        generatePanel.add(new JLabel("  (deletes and recreates all sessions for all groups)"));
        topPanel.add(generatePanel, BorderLayout.NORTH);

        // --- Group selection zone ---
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Display specific timetable"));

        comboGroup = new JComboBox<Group>();
        JButton btnDisplay = new JButton("Display");

        filterPanel.add(new JLabel("Group:"));
        filterPanel.add(comboGroup);
        filterPanel.add(btnDisplay);

        topPanel.add(filterPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // =====================================================================
        // CENTER ZONE: Timetable Grid (Days x Time Slots)
        // =====================================================================
        // Columns: Time, Monday, Tuesday, Wednesday, Thursday, Friday, Saturday
        String[] columns = new String[SessionService.DAYS.length + 1];
        columns[0] = "Time";
        for (int i = 0; i < SessionService.DAYS.length; i++) {
            columns[i + 1] = SessionService.DAYS[i];
        }

        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(40); // Taller rows for grid display
        add(new JScrollPane(table), BorderLayout.CENTER);

        // =====================================================================
        // BOTTOM ZONE: Hour balance per professor
        // =====================================================================
        infoHoursArea = new JTextArea(5, 40);
        infoHoursArea.setEditable(false);
        infoHoursArea.setBorder(BorderFactory.createTitledBorder("Hour balance per professor"));
        add(new JScrollPane(infoHoursArea), BorderLayout.SOUTH);

        // =====================================================================
        // Actions
        // =====================================================================

        // Display the grid for the selected group
        btnDisplay.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                displayGrid();
            }
        });
        
        // Update directly upon selection change
        comboGroup.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                displayGrid();
            }
        });

        // Launch automatic generation
        btnGenerate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionGenerate();
            }
        });

        // Initial load
        refreshLists();
        displayGrid();
        updateHourBalance();
    }

    // -------------------------------------------------------------------------
    // Reloads the group list
    // -------------------------------------------------------------------------
    private void refreshLists() {
        ActionListener[] listeners = comboGroup.getActionListeners();
        for (ActionListener l : listeners) {
            comboGroup.removeActionListener(l);
        }

        comboGroup.removeAllItems();
        for (Group g : groupService.listAll()) {
            comboGroup.addItem(g);
        }

        for (ActionListener l : listeners) {
            comboGroup.addActionListener(l);
        }
    }

    // -------------------------------------------------------------------------
    // Displays the grid (Time / Days) for the selected group
    // -------------------------------------------------------------------------
    private void displayGrid() {
        tableModel.setRowCount(0);
        Group group = (Group) comboGroup.getSelectedItem();
        if (group == null) return;

        List<Session> sessions = sessionService.listByGroup(group);

        // For each time slot, create a row in the JTable
        for (String[] slot : SessionService.TIMESLOTS) {
            String startTime = slot[0];
            String endTime   = slot[1];
            
            Object[] row = new Object[SessionService.DAYS.length + 1];
            row[0] = startTime + " - " + endTime; // First column = Time

            // For each day, look for a session at this time slot
            for (int i = 0; i < SessionService.DAYS.length; i++) {
                String day = SessionService.DAYS[i];
                String cellContent = "";

                for (Session s : sessions) {
                    if (s.getDay().equals(day) && s.getStartTime().equals(startTime)) {
                        // Session found for this day and slot
                        cellContent = s.getSubject() + " (" + s.getProfessor().getLastName() + ")";
                        break;
                    }
                }
                row[i + 1] = cellContent;
            }
            tableModel.addRow(row);
        }

        updateHourBalance();
    }

    // -------------------------------------------------------------------------
    // Displays the balance of scheduled hours vs limit for each professor
    // -------------------------------------------------------------------------
    private void updateHourBalance() {
        StringBuilder sb = new StringBuilder();
        List<Professor> profs = professorService.listAll();

        if (profs.isEmpty()) {
            sb.append("No professors registered.");
        } else {
            for (Professor p : profs) {
                int workedHours = sessionService.countProfessorHours(p);
                int maxHours    = p.getMaxHoursPerWeek();
                int remainingHours = maxHours - workedHours;
                String status = (workedHours >= maxHours) ? " [LIMIT REACHED]" : "";
                sb.append(String.format("  %s : %dh / %dh  (%dh remaining)%s%n",
                        p.toString(), workedHours, maxHours, Math.max(0, remainingHours), status));
            }
        }

        infoHoursArea.setText(sb.toString());
    }

    // -------------------------------------------------------------------------
    // Launches automatic timetable generation
    // -------------------------------------------------------------------------
    private void actionGenerate() {
        List<Group>     groups     = groupService.listAll();
        List<Professor> professors = professorService.listAll();

        if (groups.isEmpty() || professors.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Add at least one group AND one professor before generating.",
                "Missing Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(this,
            "Generation will erase all existing sessions and create a new timetable.\nContinue?",
            "Confirm generation", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            int createdCount = sessionService.generateTimetable(groups, professors);
            JOptionPane.showMessageDialog(this,
                createdCount + " sessions were generated automatically.",
                "Generation complete", JOptionPane.INFORMATION_MESSAGE);
            
            displayGrid();
        }
    }

    // Public method to force refresh when the tab is activated
    public void refresh() {
        refreshLists();
        displayGrid();
    }
}
