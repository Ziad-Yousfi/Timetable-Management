package dao.impl;

import dao.GroupDao;
import entities.Group;
import java.util.ArrayList;
import java.util.List;

public class GroupDaoImpl implements GroupDao {

    // Simulating an in-memory database using a static ArrayList
    private static List<Group> database = new ArrayList<Group>();
    private static int autoIncrementId = 1;

    @Override
    public void add(Group group) {
        group.setId(autoIncrementId++);
        database.add(group);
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
    public List<Group> listAll() {
        return database;
    }

    // Replaces the in-memory list with deserialized data
    @Override
    public void loadAll(List<Group> list) {
        database.clear();
        database.addAll(list);
        autoIncrementId = 1;
        for (Group g : database) {
            if (g.getId() >= autoIncrementId) {
                autoIncrementId = g.getId() + 1;
            }
        }
    }
}
