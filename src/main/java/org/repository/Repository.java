package org.repository;

import org.domain.Entity;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * CRUD operations repository interface
 * @param <ID> type E must have an attribute of type ID
 * @param <E>  type of entities saved in repository
 */
public interface Repository<ID, E extends Entity<ID>> {

    /**
     * Finds an entity by its identifier.
     * @param id the id of the entity to be returned, must not be null
     * @return the entity with the specified id or null if there is no entity with the given id
     * @throws IllegalArgumentException if id is null
     */
    //gasit-entitate, else null
    E findOne(ID id);


    /**
     * Returns all entities.
     * @return an Iterable containing all entities
     */
    //return toate entitatiile
    Iterable<E> findAll();


    /**
     * Saves the given entity.
     * @param entity the entity to be saved, must not be null
     * @return null if the given entity is saved, otherwise returns the entity (if id already exists)
     * @throws IllegalArgumentException if the given entity is null
     * @throws org.domain.validators.ValidationException if the entity is not valid
     */
    //succes-null, else entitatea
    E save(E entity) ;



    /**
     * Removes the entity with the specified id.
     * @param id the id of the entity to be removed, must not be null
     * @return the removed entity or null if there is no entity with the given id
     * @throws IllegalArgumentException if the given id is null
     */
    //succes- obiectul, elsenull
    E delete(ID id);



    /**
     * Updates the given entity.
     * @param entity the entity to be updated, must not be null
     * @return null if the entity is updated, otherwise returns the entity (if id does not exist)
     * @throws IllegalArgumentException if the given entity is null
     * @throws org.domain.validators.ValidationException if the entity is not valid
     */
    //succes- null, else entitatea
    E update(E entity) ;


    //lab7
    /**
     * Generates a sequential stream over the entities in the repository.
     * @return a Stream of entities
     */
    //transforma Iterable (din findAll-ul vechi) intr-un Stream
    default Stream<E> stream() {
        return StreamSupport.stream(findAll().spliterator(), false);
    }

    /**
     * Filters the entities based on a given predicate.
     * @param filter the condition that entities must satisfy
     * @return a list of entities that match the filter
     * @throws IllegalArgumentException if the filter is null
     */
    // defULT-toate clasele care implem repo primesc gratuit
    default List<E> findAll(Predicate<E> filter) {
        if (filter == null) {
            throw new IllegalArgumentException("filter must be not null");
        }
        return stream().filter(filter).toList();
    }          //luam toate elem sub forma de stream
                        //oprim numa cele cu conditia indeplinita
                                        //lista finala
}