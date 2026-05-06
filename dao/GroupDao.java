package dao;

import entities.Group;
import java.util.List;

public interface GroupDao {
    void add(Group group);
    void delete(int id);
    List<Group> listAll();
}
