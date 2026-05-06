package dao;

import entities.Professor;
import java.util.List;

public interface ProfessorDao {
    void add(Professor professor);
    void delete(int id);
    List<Professor> listAll();
}
