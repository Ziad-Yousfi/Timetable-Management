package ui;

import service.GroupService;
import service.ProfessorService;
import service.SessionService;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

// Main window of the application "Timetable Management EMSI Rabat"
// Contains a JTabbedPane with a tab per entity
public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Timetable Management - EMSI Rabat");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center the window

        // ----------------------------------------------------------------
        // Panel creation.
        // IMPORTANT: we create a single SessionService shared between
        // SessionPanel and TimetablePanel so they see the same data.
        // Same for ProfessorService and GroupService.
        // ----------------------------------------------------------------
        final ProfessorPanel professorPanel = new ProfessorPanel();
        final GroupPanel     groupPanel     = new GroupPanel();

        // Shared services (same instance = same ArrayList in memory)
        ProfessorService professorService = professorPanel.getService();
        GroupService     groupService     = groupPanel.getService();
        SessionService   sessionService   = new SessionService();

        // ----------------------------------------------------------------
        // Load test data on startup
        // 6 professors, 5 groups, ~20 pre-scheduled sessions
        // ----------------------------------------------------------------
        DataInitializer.loadTestData(professorService, groupService, sessionService);

        // Force table refresh for the first two panels
        // (data is injected after their initial construction)
        professorPanel.refreshTable();
        groupPanel.refreshTable();

        final SessionPanel sessionPanel = new SessionPanel(professorService, groupService, sessionService);
        final TimetablePanel timetablePanel = new TimetablePanel(professorService, groupService, sessionService);

        // ----------------------------------------------------------------
        // JTabbedPane: one tab per panel
        // ----------------------------------------------------------------
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Professors", professorPanel);
        tabs.addTab("Groups",     groupPanel);
        tabs.addTab("Sessions",   sessionPanel);
        tabs.addTab("Timetable",  timetablePanel);

        // When the user clicks on "Sessions" or "Timetable",
        // we refresh the dropdown lists with current data
        tabs.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                int idx = tabs.getSelectedIndex();
                if (idx == 2) {
                    // Sessions Tab: reload prof/group combos
                    sessionPanel.refreshCombos();
                } else if (idx == 3) {
                    // Timetable Tab: refresh everything
                    timetablePanel.refresh();
                }
            }
        });

        add(tabs);
        setVisible(true);
    }
}
