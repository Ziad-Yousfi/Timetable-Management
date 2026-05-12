package entities;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

// Entity representing a professor with their dedicated subjects
// Implements Serializable for data persistence to .txt files
public class Professor implements Serializable {

    // Version UID for serialization compatibility
    private static final long serialVersionUID = 1L;

    private int id;
    private String lastName;
    private String firstName;
    private int maxHoursPerWeek;
    // Each professor has a list of subjects they can teach
    private List<String> subjects = new ArrayList<String>();

    public Professor() {}

    public Professor(String lastName, String firstName, int maxHoursPerWeek, List<String> subjects) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.maxHoursPerWeek = maxHoursPerWeek;
        this.subjects = subjects;
    }

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public int getMaxHoursPerWeek() { return maxHoursPerWeek; }
    public void setMaxHoursPerWeek(int max) { this.maxHoursPerWeek = max; }

    public List<String> getSubjects() { return subjects; }
    public void setSubjects(List<String> subjects) { this.subjects = subjects; }

    // Display subjects separated by commas (for the table)
    public String getFormattedSubjects() {
        if (subjects == null || subjects.isEmpty()) return "(none)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < subjects.size(); i++) {
            sb.append(subjects.get(i));
            if (i < subjects.size() - 1) sb.append(", ");
        }
        return sb.toString();
    }

    // Display in JComboBox
    @Override
    public String toString() {
        return firstName + " " + lastName;
    }
}
