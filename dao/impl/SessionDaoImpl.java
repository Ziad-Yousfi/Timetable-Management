package dao.impl;

import dao.SessionDao;
import entities.Session;
import java.util.ArrayList;
import java.util.List;

public class SessionDaoImpl implements SessionDao {

    // Simulating an in-memory database using a static ArrayList
    private static List<Session> database = new ArrayList<Session>();
    private static int autoIncrementId = 1;

    @Override
    public void add(Session session) {
        session.setId(autoIncrementId++);
        database.add(session);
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
    public List<Session> listAll() {
        return database;
    }

    @Override
    public void clearAll() {
        database.clear();
        autoIncrementId = 1; // Optional: reset ID counter
    }

    // Replaces the in-memory list with deserialized data
    @Override
    public void loadAll(List<Session> list) {
        database.clear();
        database.addAll(list);
        autoIncrementId = 1;
        for (Session s : database) {
            if (s.getId() >= autoIncrementId) {
                autoIncrementId = s.getId() + 1;
            }
        }
    }
}
