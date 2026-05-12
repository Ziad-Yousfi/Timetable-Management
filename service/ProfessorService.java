package service;

import dao.ProfessorDao;
import dao.impl.ProfessorDaoImpl;
import entities.Professor;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

// Service for business logic related to professors
public class ProfessorService {

    private ProfessorDao dao = new ProfessorDaoImpl();

    // Adds a professor with their subjects (CSV format: "Java,Algorithms,Python")
    public void add(String lastName, String firstName, int maxHours, String subjectsCSV) {
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be empty.");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be empty.");
        }
        if (maxHours <= 0 || maxHours > 60) {
            throw new IllegalArgumentException("Hour limit must be between 1 and 60.");
        }

        // Convert CSV string to list of subjects
        List<String> subjects = new ArrayList<String>();
        if (subjectsCSV != null && !subjectsCSV.trim().isEmpty()) {
            String[] parts = subjectsCSV.split(",");
            for (String m : parts) {
                String trimmed = m.trim();
                if (!trimmed.isEmpty()) {
                    subjects.add(trimmed);
                }
            }
        }

        Professor p = new Professor(lastName.trim(), firstName.trim(), maxHours, subjects);
        dao.add(p);
    }

    public void delete(int id) {
        dao.delete(id);
    }

    public List<Professor> listAll() {
        return dao.listAll();
    }

    // Loads deserialized professors into the DAO
    public void loadAll(List<Professor> list) {
        dao.loadAll(list);
    }
}
