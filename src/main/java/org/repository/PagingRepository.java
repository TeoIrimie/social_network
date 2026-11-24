package org.repository;

import org.domain.Entity;
import org.util.paging.Page;
import org.util.paging.Pageable;

/**
 * @param <ID> - type E must have an attribute of type ID
 * @param <E>  - type of entities saved in repository
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {

    /**
     * @param pageable - the number and the size of the requested page
     * @return the entities of the page, ordered by id, and the total number of entities
     */
    Page<E> findAllOnPage(Pageable pageable);
}