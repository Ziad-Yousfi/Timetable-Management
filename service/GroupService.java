package service;

import dao.GroupDao;
import dao.impl.GroupDaoImpl;
import entities.Group;
import java.util.List;

// Service for business logic related to groups
public class GroupService {

    private GroupDao dao = new GroupDaoImpl();

    public void add(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Group name cannot be empty.");
        }
        dao.add(new Group(name.trim()));
    }

    public void delete(int id) {
        dao.delete(id);
    }

    public List<Group> listAll() {
        return dao.listAll();
    }

    // Loads deserialized groups into the DAO
    public void loadAll(List<Group> list) {
        dao.loadAll(list);
    }
}
