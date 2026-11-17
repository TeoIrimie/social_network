package org.repository;

import org.domain.Entity;
import org.domain.validators.Validator;

import java.util.HashMap;
import java.util.Map;

public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID, E> {

    private Validator<E> validator;
    private Map<ID, E> entities;

    public InMemoryRepository(Validator<E> validator) {
        this.validator = validator;
        entities = new HashMap<>();
    }

    @Override
    public E findOne(ID id) {
        if (id == null) throw new IllegalArgumentException("id u trebuie sa fie null");
        return entities.get(id);
    }

    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    @Override
    public E save(E entity) {
        if (entity == null) throw new IllegalArgumentException("entity nu trebuie sa fie null");
        if (entity.getId() == null)
            throw new IllegalArgumentException("id nu poate fii null");
        validator.validate(entity);
        if (entities.get(entity.getId()) != null) {
            return entity;
        }
        entities.put(entity.getId(), entity);
        return null;
    }

    @Override
    public E delete(ID id) {
            //exceptie id=null
        if (id == null) {
            throw new IllegalArgumentException("id nu trebuie sa fie null");
        }

        return entities.remove(id);
    }

    @Override
    public E update(E entity) {
        if (entity == null) throw new IllegalArgumentException("entity nu trebuie sa fie null");
        validator.validate(entity);


        if (!entities.containsKey(entity.getId())) {
            return entity;
        }

        entities.put(entity.getId(), entity);
        return null;
    }
}