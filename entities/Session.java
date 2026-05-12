package entities;

import java.io.Serializable;

// Entity representing a course session
// Implements Serializable for data persistence to .txt files
public class Session implements Serializable {

    // Version UID for serialization compatibility
    private static final long serialVersionUID = 1L;

    private int id;
    private String day;
    private String startTime;
    private String endTime;
    private String subject;

    // A session links a professor to a group
    private Professor professor;
    private Group group;

    public Session() {}

    public Session(String day, String startTime, String endTime, String subject, Professor professor, Group group) {
        this.day = day;
        this.startTime = startTime;
        this.endTime = endTime;
        this.subject = subject;
        this.professor = professor;
        this.group = group;
    }

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDay() { return day; }
    public void setDay(String day) { this.day = day; }

    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public Professor getProfessor() { return professor; }
    public void setProfessor(Professor professor) { this.professor = professor; }

    public Group getGroup() { return group; }
    public void setGroup(Group group) { this.group = group; }
}
