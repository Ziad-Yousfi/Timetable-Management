package dao;

import entities.Session;
import java.util.List;

public interface SessionDao {
    void add(Session session);
    void delete(int id);
    List<Session> listAll();
    void clearAll(); // Used when regenerating the entire timetable
}
