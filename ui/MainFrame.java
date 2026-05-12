package ui;

import service.DataSerializer;
import service.GroupService;
import service.ProfessorService;
import service.SessionService;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;

// Main window of the application "Timetable Management EMSI Rabat"
// Contains a JTabbedPane with a tab per entity + File menu for serialization
public class MainFrame extends JFrame {

    // References to panels for refreshing after data load
    private ProfessorPanel professorPanel;
    private GroupPanel groupPanel;
    private SessionPanel sessionPanel;
    private TimetablePanel timetablePanel;

    // Shared services
    private ProfessorService professorService;
    private GroupService groupService;
    private SessionService sessionService;

    public MainFrame() {
        setTitle("Timetable Management - EMSI Rabat");
        setSize(950, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // center the window

        // ----------------------------------------------------------------
        // Panel creation.
        // IMPORTANT: we create a single SessionService shared between
        // SessionPanel and TimetablePanel so they see the same data.
        // Same for ProfessorService and GroupService.
        // ----------------------------------------------------------------
        professorPanel = new ProfessorPanel();
        groupPanel     = new GroupPanel();

        // Shared services (same instance = same ArrayList in memory)
        professorService = professorPanel.getService();
        groupService     = groupPanel.getService();
        sessionService   = new SessionService();

        // ----------------------------------------------------------------
        // DATA LOADING: Try to load serialized data from .txt files
        // If files don't exist, fall back to DataInitializer test data
        // ----------------------------------------------------------------
        boolean dataLoaded = DataSerializer.loadAll(professorService, groupService, sessionService);
        if (!dataLoaded) {
            // No saved files found → load default test data
            DataInitializer.loadTestData(professorService, groupService, sessionService);
        }

        // Force table refresh for the first two panels
        // (data is injected after their initial construction)
        professorPanel.refreshTable();
        groupPanel.refreshTable();

        sessionPanel   = new SessionPanel(professorService, groupService, sessionService);
        timetablePanel = new TimetablePanel(professorService, groupService, sessionService);

        // ----------------------------------------------------------------
        // MENU BAR: File menu with Save, Load, Export and Quit
        // ----------------------------------------------------------------
        JMenuBar menuBar = createMenuBar();
        setJMenuBar(menuBar);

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

    // =========================================================================
    // Creates the menu bar with File menu (Save, Load, Export, Quit)
    // =========================================================================
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // --- File Menu ---
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        // Save (Ctrl+S) → Serialize all data to .txt files
        JMenuItem saveItem = new JMenuItem("Save Data");
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionSave();
            }
        });

        // Save As (Ctrl+Shift+S) → Serialize to a custom directory
        JMenuItem saveAsItem = new JMenuItem("Save As...");
        saveAsItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S,
                KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
        saveAsItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionSaveAs();
            }
        });

        // Load (Ctrl+O) → Deserialize all data from default data/ directory
        JMenuItem loadItem = new JMenuItem("Load Data");
        loadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O, KeyEvent.CTRL_DOWN_MASK));
        loadItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionLoad();
            }
        });

        // Load From (Ctrl+Shift+O) → Deserialize from a custom directory
        JMenuItem loadFromItem = new JMenuItem("Load From...");
        loadFromItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_O,
                KeyEvent.CTRL_DOWN_MASK | KeyEvent.SHIFT_DOWN_MASK));
        loadFromItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionLoadFrom();
            }
        });

        // Export readable text (Ctrl+E) → Human-readable .txt export
        JMenuItem exportItem = new JMenuItem("Export Readable Text...");
        exportItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_E, KeyEvent.CTRL_DOWN_MASK));
        exportItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                actionExport();
            }
        });

        // Quit (Ctrl+Q)
        JMenuItem quitItem = new JMenuItem("Quit");
        quitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, KeyEvent.CTRL_DOWN_MASK));
        quitItem.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                // Ask to save before quitting
                int choice = JOptionPane.showConfirmDialog(MainFrame.this,
                        "Save data before quitting?", "Quit",
                        JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice == JOptionPane.YES_OPTION) {
                    actionSave();
                    System.exit(0);
                } else if (choice == JOptionPane.NO_OPTION) {
                    System.exit(0);
                }
                // Cancel → do nothing
            }
        });

        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(loadItem);
        fileMenu.add(loadFromItem);
        fileMenu.addSeparator();
        fileMenu.add(exportItem);
        fileMenu.addSeparator();
        fileMenu.add(quitItem);

        menuBar.add(fileMenu);
        return menuBar;
    }

    // =========================================================================
    // ACTION: Save all data via serialization
    // =========================================================================
    private void actionSave() {
        try {
            DataSerializer.saveAll(professorService, groupService, sessionService);
            JOptionPane.showMessageDialog(this,
                    "Data saved successfully!\n\nFiles:\n"
                    + "  • data/professors.txt\n"
                    + "  • data/groups.txt\n"
                    + "  • data/sessions.txt",
                    "Save Complete", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error saving data:\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // =========================================================================
    // ACTION: Save As → Serialize to a user-chosen directory
    // =========================================================================
    private void actionSaveAs() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose directory to save serialized data");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                String dirPath = chooser.getSelectedFile().getAbsolutePath();
                DataSerializer.saveAllTo(professorService, groupService, sessionService, dirPath);
                JOptionPane.showMessageDialog(this,
                        "Data saved to:\n" + dirPath + "\n\nFiles:\n"
                        + "  • professors.txt\n"
                        + "  • groups.txt\n"
                        + "  • sessions.txt",
                        "Save Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error saving data:\n" + ex.getMessage(),
                        "Save Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    // =========================================================================
    // ACTION: Load all data from default serialized files
    // =========================================================================
    private void actionLoad() {
        if (!DataSerializer.dataFilesExist()) {
            JOptionPane.showMessageDialog(this,
                    "No saved data files found.\nSave data first using File > Save.",
                    "No Data", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Loading will replace all current data with saved data.\nContinue?",
                "Confirm Load", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = DataSerializer.loadAll(professorService, groupService, sessionService);
            if (success) {
                // Refresh all UI panels with the loaded data
                refreshAllPanels();
                JOptionPane.showMessageDialog(this,
                        "Data loaded successfully!\n\n"
                        + "  • " + professorService.listAll().size() + " professors\n"
                        + "  • " + groupService.listAll().size() + " groups\n"
                        + "  • " + sessionService.listAll().size() + " sessions",
                        "Load Complete", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error loading data. Files may be corrupted.",
                        "Load Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // =========================================================================
    // ACTION: Export human-readable text file
    // =========================================================================
    private void actionExport() {
        // Open a file chooser so the user picks the export location
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Timetable as Text");
        chooser.setSelectedFile(new File("emploi_du_temps_export.txt"));
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Text Files (*.txt)", "txt"));

        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            // Add .txt extension if missing
            if (!file.getName().toLowerCase().endsWith(".txt")) {
                file = new File(file.getAbsolutePath() + ".txt");
            }
            try {
                DataSerializer.exportReadable(professorService, groupService, sessionService,
                        file.getAbsolutePath());
                JOptionPane.showMessageDialog(this,
                        "Export saved to:\n" + file.getAbsolutePath(),
                        "Export Complete", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this,
                        "Error exporting:\n" + ex.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    // =========================================================================
    // ACTION: Load From → Deserialize from a user-chosen directory
    // The directory must contain professors.txt, groups.txt, sessions.txt
    // =========================================================================
    private void actionLoadFrom() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose directory containing serialized data (professors.txt, groups.txt, sessions.txt)");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            String dirPath = chooser.getSelectedFile().getAbsolutePath();

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Loading will replace all current data with data from:\n" + dirPath + "\nContinue?",
                    "Confirm Load", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                boolean success = DataSerializer.loadAllFrom(
                        professorService, groupService, sessionService, dirPath);
                if (success) {
                    refreshAllPanels();
                    JOptionPane.showMessageDialog(this,
                            "Data loaded from:\n" + dirPath + "\n\n"
                            + "  • " + professorService.listAll().size() + " professors\n"
                            + "  • " + groupService.listAll().size() + " groups\n"
                            + "  • " + sessionService.listAll().size() + " sessions",
                            "Load Complete", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "Error: The selected directory must contain:\n"
                            + "  • professors.txt\n"
                            + "  • groups.txt\n"
                            + "  • sessions.txt\n\n"
                            + "Make sure all 3 files are present and not corrupted.",
                            "Load Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    // =========================================================================
    // Refreshes all UI panels after loading data
    // =========================================================================
    private void refreshAllPanels() {
        professorPanel.refreshTable();
        groupPanel.refreshTable();
        sessionPanel.refreshCombos();
        sessionPanel.refreshTable();
        timetablePanel.refresh();
    }
}
