package org.util.paging;

import java.util.List;

/**
 * @param elementsOnPage        the elements of the requested page
 * @param totalNumberOfElements the number of elements on all pages
 * @param <E>                   the type of the elements
 */
public record Page<E>(List<E> elementsOnPage, int totalNumberOfElements) {
}