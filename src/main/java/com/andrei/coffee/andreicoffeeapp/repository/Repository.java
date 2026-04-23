package com.andrei.coffee.andreicoffeeapp.repository;

import com.andrei.coffee.andreicoffeeapp.domain.Entity;
import java.util.List;
import java.sql.SQLException;
import java.util.Optional;

/**
 * generic interface for data access operations
 *
 * @param <ID> the type of the id
 * @param <T> the entity type
 */
public interface Repository<ID, T extends Entity<ID>> {
    Optional<T> findById(ID id) throws SQLException;
    List<T> findAll() throws SQLException;
    T save(T entity) throws SQLException;
    void delete(ID id) throws SQLException;
}