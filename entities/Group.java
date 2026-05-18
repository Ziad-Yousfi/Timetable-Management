package entities;

import java.io.Serializable;

// Entity representing a group of students (e.g., IIR3-G1)
// Implements Serializable for data persistence to .txt files
public class Group implements Serializable {

    // Version UID for serialization compatibility
    private static final long serialVersionUID = 1L;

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
