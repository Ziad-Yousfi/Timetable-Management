package service;

import entities.Group;
import entities.Professor;
import entities.Session;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

// =============================================================================
// DataSerializer - Handles serialization/deserialization of all application data
// Uses Java ObjectOutputStream/ObjectInputStream to write/read .txt files
// =============================================================================
public class DataSerializer {

    // Directory where serialized data files are stored
    private static final String DATA_DIR = "data";

    // File paths for each entity type
    private static final String PROFESSORS_FILE = DATA_DIR + File.separator + "professors.txt";
    private static final String GROUPS_FILE     = DATA_DIR + File.separator + "groups.txt";
    private static final String SESSIONS_FILE   = DATA_DIR + File.separator + "sessions.txt";

    // -------------------------------------------------------------------------
    // SAVE ALL: Serializes professors, groups, and sessions to .txt files
    // Uses ObjectOutputStream for Java binary serialization
    // -------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static void saveAll(ProfessorService profService,
                               GroupService groupService,
                               SessionService sessionService) throws IOException {

        // Create data directory if it doesn't exist
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // Serialize professors list
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(PROFESSORS_FILE))) {
            oos.writeObject(new ArrayList<Professor>(profService.listAll()));
        }

        // Serialize groups list
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(GROUPS_FILE))) {
            oos.writeObject(new ArrayList<Group>(groupService.listAll()));
        }

        // Serialize sessions list
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(SESSIONS_FILE))) {
            oos.writeObject(new ArrayList<Session>(sessionService.listAll()));
        }

        System.out.println("[DataSerializer] Data saved to " + DATA_DIR + "/");
    }

    // -------------------------------------------------------------------------
    // LOAD ALL: Deserializes professors, groups, and sessions from .txt files
    // Returns true if loading succeeded, false otherwise
    // -------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static boolean loadAll(ProfessorService profService,
                                  GroupService groupService,
                                  SessionService sessionService) {

        // Check if files exist before attempting to load
        if (!dataFilesExist()) {
            System.out.println("[DataSerializer] No saved data found. Using default data.");
            return false;
        }

        try {
            // Deserialize professors
            List<Professor> professors;
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(PROFESSORS_FILE))) {
                professors = (List<Professor>) ois.readObject();
            }

            // Deserialize groups
            List<Group> groups;
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(GROUPS_FILE))) {
                groups = (List<Group>) ois.readObject();
            }

            // Deserialize sessions
            List<Session> sessions;
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(SESSIONS_FILE))) {
                sessions = (List<Session>) ois.readObject();
            }

            // Inject deserialized data into services (and through them, into DAOs)
            profService.loadAll(professors);
            groupService.loadAll(groups);
            sessionService.loadAll(sessions);

            System.out.println("[DataSerializer] Data loaded: "
                    + professors.size() + " professors, "
                    + groups.size() + " groups, "
                    + sessions.size() + " sessions.");
            return true;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[DataSerializer] Error loading data: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Checks if data files exist in the default directory
    // -------------------------------------------------------------------------
    public static boolean dataFilesExist() {
        return new File(PROFESSORS_FILE).exists()
            && new File(GROUPS_FILE).exists()
            && new File(SESSIONS_FILE).exists();
    }

    // -------------------------------------------------------------------------
    // SAVE ALL TO: Serializes data to a custom directory chosen by the user
    // -------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static void saveAllTo(ProfessorService profService,
                                 GroupService groupService,
                                 SessionService sessionService,
                                 String dirPath) throws IOException {

        // Create directory if it doesn't exist
        File dir = new File(dirPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String profFile    = dirPath + File.separator + "professors.txt";
        String groupFile   = dirPath + File.separator + "groups.txt";
        String sessionFile = dirPath + File.separator + "sessions.txt";

        // Serialize professors
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(profFile))) {
            oos.writeObject(new ArrayList<Professor>(profService.listAll()));
        }

        // Serialize groups
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(groupFile))) {
            oos.writeObject(new ArrayList<Group>(groupService.listAll()));
        }

        // Serialize sessions
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(sessionFile))) {
            oos.writeObject(new ArrayList<Session>(sessionService.listAll()));
        }

        System.out.println("[DataSerializer] Data saved to: " + dirPath);
    }

    // -------------------------------------------------------------------------
    // LOAD ALL FROM: Deserializes data from a custom directory chosen by user
    // Returns true if loading succeeded, false otherwise
    // -------------------------------------------------------------------------
    @SuppressWarnings("unchecked")
    public static boolean loadAllFrom(ProfessorService profService,
                                      GroupService groupService,
                                      SessionService sessionService,
                                      String dirPath) {

        String profFile    = dirPath + File.separator + "professors.txt";
        String groupFile   = dirPath + File.separator + "groups.txt";
        String sessionFile = dirPath + File.separator + "sessions.txt";

        // Check that files exist in the chosen directory
        if (!new File(profFile).exists()
                || !new File(groupFile).exists()
                || !new File(sessionFile).exists()) {
            System.err.println("[DataSerializer] Missing files in: " + dirPath);
            return false;
        }

        try {
            // Deserialize professors
            List<Professor> professors;
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(profFile))) {
                professors = (List<Professor>) ois.readObject();
            }

            // Deserialize groups
            List<Group> groups;
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(groupFile))) {
                groups = (List<Group>) ois.readObject();
            }

            // Deserialize sessions
            List<Session> sessions;
            try (ObjectInputStream ois = new ObjectInputStream(
                    new FileInputStream(sessionFile))) {
                sessions = (List<Session>) ois.readObject();
            }

            // Inject into services
            profService.loadAll(professors);
            groupService.loadAll(groups);
            sessionService.loadAll(sessions);

            System.out.println("[DataSerializer] Data loaded from: " + dirPath
                    + " (" + professors.size() + " profs, "
                    + groups.size() + " groups, "
                    + sessions.size() + " sessions)");
            return true;

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[DataSerializer] Error loading from " + dirPath + ": " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // EXPORT READABLE: Exports a human-readable text version of all data
    // -------------------------------------------------------------------------
    public static void exportReadable(ProfessorService profService,
                                      GroupService groupService,
                                      SessionService sessionService,
                                      String filePath) throws IOException {

        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {

            // ---- Header ----
            pw.println("================================================================");
            pw.println("       EMPLOI DU TEMPS - EMSI Rabat");
            pw.println("       Export generated on: " + new java.util.Date());
            pw.println("================================================================");
            pw.println();

            // ---- Professors section ----
            pw.println("======================== PROFESSORS ============================");
            pw.println(String.format("%-5s %-15s %-15s %-10s %s",
                    "ID", "Last Name", "First Name", "Max h/w", "Subjects"));
            pw.println("----------------------------------------------------------------");
            for (Professor p : profService.listAll()) {
                pw.println(String.format("%-5d %-15s %-15s %-10s %s",
                        p.getId(), p.getLastName(), p.getFirstName(),
                        p.getMaxHoursPerWeek() + "h", p.getFormattedSubjects()));
            }
            pw.println();

            // ---- Groups section ----
            pw.println("========================== GROUPS ==============================");
            pw.println(String.format("%-5s %s", "ID", "Name"));
            pw.println("----------------------------------------------------------------");
            for (Group g : groupService.listAll()) {
                pw.println(String.format("%-5d %s", g.getId(), g.getName()));
            }
            pw.println();

            // ---- Sessions section ----
            pw.println("========================= SESSIONS =============================");
            pw.println(String.format("%-10s %-15s %-15s %-15s %-15s %s",
                    "Day", "Time", "Subject", "Professor", "Group", "ID"));
            pw.println("---------------------------------------------------------------------------------------");
            for (Session s : sessionService.listAll()) {
                String timeRange = s.getStartTime() + " - " + s.getEndTime();
                String profName = s.getProfessor().getLastName() + " " + s.getProfessor().getFirstName();
                pw.println(String.format("%-10s %-15s %-15s %-15s %-15s %d",
                        s.getDay(), timeRange, s.getSubject(), profName, s.getGroup().getName(), s.getId()));
            }
            pw.println();

            pw.println("================================================================");
            pw.println("                      FIN DU RAPPORT");
            pw.println("================================================================");
        }

        System.out.println("[DataSerializer] Readable export saved to: " + filePath);
    }
}
