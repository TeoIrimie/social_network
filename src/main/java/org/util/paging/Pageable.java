package org.util.paging;

/**
 * The requested page: its number (starting from 0) and its size.
 *
 * @param pageNumber the number of the page, starting from 0
 * @param pageSize   the number of elements on a page
 */
public record Pageable(int pageNumber, int pageSize) {

    /**
     * @return the number of rows to be skipped to reach this page
     */
    public int offset() {
        return pageNumber * pageSize;
    }
}