package com.gym.repository;

import com.gym.model.Identifiable;
import java.util.List;
import java.util.Optional;

public interface Repository<T extends Identifiable> {
    void save(T entity);
    Optional<T> findById(String id);
    List<T> findAll();
    boolean deleteById(String id);
    boolean existsById(String id);
    void clear();
}
