package service;

import dao.SessionDao;
import dao.impl.SessionDaoImpl;
import entities.Group;
import entities.Professor;
import entities.Session;
import java.util.ArrayList;
import java.util.List;

// Service for business logic related to sessions
// Handles: conflicts, hour limits, automatic generation by dedicated subjects
public class SessionService {

    private SessionDao dao = new SessionDaoImpl();

    // Fixed 2-hour time slots
    public static final String[][] TIMESLOTS = {
        {"08:00", "10:00"},
        {"10:00", "12:00"},
        {"14:00", "16:00"},
        {"16:00", "18:00"}
    };

    // Days of the week
    public static final String[] DAYS = {
        "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
    };

    // -------------------------------------------------------------------------
    // Manual addition with conflict and hour limit checks
    // -------------------------------------------------------------------------
    public void add(String day, String startTime, String endTime,
                    String subject, Professor professor, Group group) {

        // Check 1: Professor's weekly hour limit
        int currentHours = countProfessorHours(professor);
        if (currentHours + 2 > professor.getMaxHoursPerWeek()) {
            throw new IllegalArgumentException(
                "LIMIT REACHED: " + professor + " already has " + currentHours + "h/"
                + professor.getMaxHoursPerWeek() + "h this week.");
        }

        // Check 2: Schedule conflicts (same prof or same group in the same slot)
        for (Session s : dao.listAll()) {
            if (s.getDay().equals(day) && s.getStartTime().equals(startTime)) {
                if (s.getProfessor().getId() == professor.getId()) {
                    throw new IllegalArgumentException(
                        "CONFLICT: " + professor + " is already busy on " + day + " at " + startTime);
                }
                if (s.getGroup().getId() == group.getId()) {
                    throw new IllegalArgumentException(
                        "CONFLICT: Group " + group + " already has a class on " + day + " at " + startTime);
                }
            }
        }

        dao.add(new Session(day, startTime, endTime, subject, professor, group));
    }

    public void delete(int id) {
        dao.delete(id);
    }

    public List<Session> listAll() {
        return dao.listAll();
    }

    // -------------------------------------------------------------------------
    // Counts scheduled hours this week for a professor (each session = 2h)
    // -------------------------------------------------------------------------
    public int countProfessorHours(Professor prof) {
        int total = 0;
        for (Session s : dao.listAll()) {
            if (s.getProfessor().getId() == prof.getId()) {
                total += 2;
            }
        }
        return total;
    }

    // Checks if a professor is already busy at a given slot
    private boolean isProfessorBusy(Professor prof, String day, String startTime) {
        for (Session s : dao.listAll()) {
            if (s.getProfessor().getId() == prof.getId()
                    && s.getDay().equals(day)
                    && s.getStartTime().equals(startTime)) {
                return true;
            }
        }
        return false;
    }

    // Checks if a group already has a class at a given slot
    private boolean isGroupBusy(Group group, String day, String startTime) {
        for (Session s : dao.listAll()) {
            if (s.getGroup().getId() == group.getId()
                    && s.getDay().equals(day)
                    && s.getStartTime().equals(startTime)) {
                return true;
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // AUTOMATIC GENERATION of the timetable
    //
    // Each professor ONLY teaches their dedicated subjects.
    // The subject is chosen in rotation from their own list.
    // Respected constraints:
    //   - professor's weekly hour limit
    //   - no professor conflict (one prof = one class per slot)
    //   - no group conflict (one group = one class per slot)
    //
    // Returns the number of generated sessions.
    // -------------------------------------------------------------------------
    public int generateTimetable(List<Group> groups, List<Professor> professors) {

        // Clear existing timetable before regenerating
        dao.clearAll();

        // Counters to rotate each prof's subjects
        int[] subjectIndex = new int[professors.size()];

        int createdSessionsCount = 0;

        for (String day : DAYS) {
            for (String[] slot : TIMESLOTS) {
                String startTime = slot[0];
                String endTime   = slot[1];

                for (Group group : groups) {

                    // Skip if this group already has a class in this slot
                    if (isGroupBusy(group, day, startTime)) {
                        continue;
                    }

                    // Look for an available professor who has defined subjects
                    for (int i = 0; i < professors.size(); i++) {
                        Professor prof = professors.get(i);

                        // Ignore professors with no assigned subjects
                        if (prof.getSubjects().isEmpty()) {
                            continue;
                        }

                        boolean underLimit = (countProfessorHours(prof) + 2) <= prof.getMaxHoursPerWeek();
                        boolean isFree = !isProfessorBusy(prof, day, startTime);

                        if (underLimit && isFree) {
                            // Choose the next subject for this professor (in rotation)
                            List<String> theirSubjects = prof.getSubjects();
                            String subject = theirSubjects.get(subjectIndex[i] % theirSubjects.size());
                            subjectIndex[i]++;

                            dao.add(new Session(day, startTime, endTime, subject, prof, group));
                            createdSessionsCount++;
                            break; // one prof per group per slot
                        }
                    }
                }
            }
        }

        return createdSessionsCount;
    }

    // -------------------------------------------------------------------------
    // Filters for displaying the timetable
    // -------------------------------------------------------------------------
    public List<Session> listByGroup(Group group) {
        List<Session> result = new ArrayList<Session>();
        for (Session s : dao.listAll()) {
            if (s.getGroup().getId() == group.getId()) {
                result.add(s);
            }
        }
        return result;
    }

    public List<Session> listByProfessor(Professor prof) {
        List<Session> result = new ArrayList<Session>();
        for (Session s : dao.listAll()) {
            if (s.getProfessor().getId() == prof.getId()) {
                result.add(s);
            }
        }
        return result;
    }

    // Loads deserialized sessions into the DAO
    public void loadAll(List<Session> list) {
        dao.loadAll(list);
    }
}
