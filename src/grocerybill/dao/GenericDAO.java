package grocerybill.dao;

import java.util.List;

public interface GenericDAO<T> {
    void save(T t) throws Exception;
    void update(T t) throws Exception;
    void delete(long id) throws Exception;
    T getById(long id) throws Exception;
    List<T> getAll() throws Exception;
}
