package atm.repository;

import java.util.List;

public interface Repository<T> {
    boolean save(T item);
    T findById(String id);
    List<T> findAll();
    boolean update(T item);
    boolean delete(String id);
}
