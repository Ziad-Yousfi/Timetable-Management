package dao.impl;

import dao.ProfessorDao;
import entities.Professor;
import java.util.ArrayList;
import java.util.List;

public class ProfessorDaoImpl implements ProfessorDao {

    // Simulating an in-memory database using a static ArrayList
    private static List<Professor> database = new ArrayList<Professor>();
    private static int autoIncrementId = 1;

    @Override
    public void add(Professor professor) {
        professor.setId(autoIncrementId++);
        database.add(professor);
    }

    @Override
    public void delete(int id) {
        for (int i = 0; i < database.size(); i++) {
            if (database.get(i).getId() == id) {
                database.remove(i);
                break;
            }
        }
    }

    @Override
    public List<Professor> listAll() {
        return database;
    }

    // Replaces the in-memory list with deserialized data
    // Recalculates the auto-increment ID from the max existing ID
    @Override
    public void loadAll(List<Professor> list) {
        database.clear();
        database.addAll(list);
        // Recalculate auto-increment to avoid ID conflicts
        autoIncrementId = 1;
        for (Professor p : database) {
            if (p.getId() >= autoIncrementId) {
                autoIncrementId = p.getId() + 1;
            }
        }
    }
}
