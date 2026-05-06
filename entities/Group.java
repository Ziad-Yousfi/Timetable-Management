package entities;

// Entity representing a group of students (e.g., IIR3-G1)
public class Group {

    private int id;
    private String name;

    public Group() {}

    public Group(String name) {
        this.name = name;
    }

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    // Display in JComboBox
    @Override
    public String toString() {
        return name;
    }
}
