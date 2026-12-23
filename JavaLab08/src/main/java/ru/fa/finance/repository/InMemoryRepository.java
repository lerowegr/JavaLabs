package ru.fa.finance.repository;

import ru.fa.finance.model.Identifiable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryRepository<
        T extends Identifiable<ID>,
        ID
        > implements Repository<T, ID> {

    private final Map<ID, T> storage = new LinkedHashMap<>();

    @Override
    public void save(T entity) {

        if (entity == null) {
            throw new IllegalArgumentException(
                    "Объект не должен быть null"
            );
        }

        if (entity.getId() == null) {
            throw new IllegalArgumentException(
                    "Идентификатор не должен быть null"
            );
        }

        storage.put(entity.getId(), entity);
    }

    @Override
    public Optional<T> findById(ID id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Идентификатор не должен быть null"
            );
        }

        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<T> findAll() {

        return new ArrayList<>(storage.values());
    }

    @Override
    public boolean deleteById(ID id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Идентификатор не должен быть null"
            );
        }

        return storage.remove(id) != null;
    }
}