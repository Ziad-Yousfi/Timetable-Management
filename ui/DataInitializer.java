package ui;

import service.GroupService;
import service.ProfessorService;
import service.SessionService;
import entities.Professor;
import entities.Group;
import java.util.List;

// Utility class: injects realistic test data on startup
// Each professor has their dedicated subjects
public class DataInitializer {

    public static void loadTestData(ProfessorService profService,
                                    GroupService groupService,
                                    SessionService sessionService) {

        // =====================================================================
        // PROFESSORS — format: lastName, firstName, maxHours, "Subject1,Subject2,..."
        // =====================================================================
        profService.add("Alaoui",  "Mohammed", 20, "Algorithms,Java,Data Structures");
        profService.add("Benali",  "Fatima",   16, "Networking,Security,Systems Administration");
        profService.add("Rachidi", "Youssef",  24, "Databases,Python,Big Data");
        profService.add("Tazi",    "Leila",    18, "Mathematics,Technical English,Probability");
        profService.add("Idrissi", "Hassan",   20, "DevOps,Cloud Computing,Virtualization");
        profService.add("Chraibi", "Karim",    12, "Electronics,Architecture,Embedded Systems");

        // =====================================================================
        // GROUPS (EMSI Rabat majors)
        // =====================================================================
        groupService.add("IIR3-G1");
        groupService.add("IIR3-G2");
        groupService.add("GL2-G1");
        groupService.add("RT2-G1");
        groupService.add("BI3-G1");

        // =====================================================================
        // PRE-SCHEDULED SESSIONS — each prof only teaches their subjects
        // =====================================================================
        List<Professor> profs  = profService.listAll();
        List<Group>     groups = groupService.listAll();

        Professor alaoui  = profs.get(0);
        Professor benali  = profs.get(1);
        Professor rachidi = profs.get(2);
        Professor tazi    = profs.get(3);
        Professor idrissi = profs.get(4);
        Professor chraibi = profs.get(5);

        Group iir3g1 = groups.get(0);
        Group iir3g2 = groups.get(1);
        Group gl2g1  = groups.get(2);
        Group rt2g1  = groups.get(3);
        Group bi3g1  = groups.get(4);

        // --- Monday ---
        sessionService.add("Monday", "08:00", "10:00", "Algorithms",             alaoui,  iir3g1);
        sessionService.add("Monday", "08:00", "10:00", "Networking",             benali,  iir3g2);
        sessionService.add("Monday", "08:00", "10:00", "Databases",              rachidi, gl2g1);
        sessionService.add("Monday", "10:00", "12:00", "Mathematics",            tazi,    iir3g1);
        sessionService.add("Monday", "10:00", "12:00", "Java",                   alaoui,  iir3g2);
        sessionService.add("Monday", "10:00", "12:00", "Security",               benali,  rt2g1);
        sessionService.add("Monday", "14:00", "16:00", "Python",                 rachidi, iir3g1);
        sessionService.add("Monday", "14:00", "16:00", "Electronics",            chraibi, gl2g1);
        sessionService.add("Monday", "16:00", "18:00", "Technical English",      tazi,    iir3g2);
        sessionService.add("Monday", "16:00", "18:00", "DevOps",                 idrissi, bi3g1);

        // --- Tuesday ---
        sessionService.add("Tuesday", "08:00", "10:00", "Java",                   alaoui,  gl2g1);
        sessionService.add("Tuesday", "08:00", "10:00", "Probability",            tazi,    iir3g1);
        sessionService.add("Tuesday", "10:00", "12:00", "Systems Administration", benali,  rt2g1);
        sessionService.add("Tuesday", "10:00", "12:00", "Big Data",               rachidi, bi3g1);
        sessionService.add("Tuesday", "14:00", "16:00", "Cloud Computing",        idrissi, iir3g1);
        sessionService.add("Tuesday", "14:00", "16:00", "Data Structures",        alaoui,  rt2g1);

        // --- Wednesday ---
        sessionService.add("Wednesday", "08:00", "10:00", "Python",               rachidi, iir3g2);
        sessionService.add("Wednesday", "08:00", "10:00", "Architecture",         chraibi, bi3g1);
        sessionService.add("Wednesday", "10:00", "12:00", "Virtualization",       idrissi, gl2g1);
        sessionService.add("Wednesday", "14:00", "16:00", "Mathematics",          tazi,    rt2g1);

        System.out.println("[DataInitializer] " + sessionService.listAll().size() + " sessions loaded.");
    }
}
