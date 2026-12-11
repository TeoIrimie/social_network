package org.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Entity representing a friend request between two users.
 */
public class CererePrietenie extends Entity<Long> {
    private Long from;
    private Long to;
    private StatusCerere status;
    private LocalDateTime date;


    //2 CONSTRUCTORI


    /**
     * Creates a new pending friend request with the current timestamp.
     *
     * @param from the ID of the sender user
     * @param to   the ID of the receiver user
     */
    //PT CERERE NOUA
    public CererePrietenie(Long from, Long to) {
        this.from = from;
        this.to = to;
        this.status = StatusCerere.PENDING;
        this.date = LocalDateTime.now();
    }

    /**
     * Creates a friend request with all fields specified.
     *
     * @param from   the ID of the sender user
     * @param to     the ID of the receiver user
     * @param status the status of the request
     * @param date   the creation date and time of the request
     */
    //CERE EXISTENTA, CITIRE DIN DB
    public CererePrietenie(Long from, Long to, StatusCerere status, LocalDateTime date) {
        this.from = from;
        this.to = to;
        this.status = status;
        this.date = date;
    }

    /**
     * Returns the sender user ID.
     *
     * @return the sender user ID
     */
    public Long getFrom() {
        return from;
    }

    /**
     * Sets the sender user ID.
     *
     * @param from the sender user ID
     */
    public void setFrom(Long from) {
        this.from = from;
    }

    /**
     * Returns the receiver user ID.
     *
     * @return the receiver user ID
     */
    public Long getTo() {
        return to;
    }

    /**
     * Sets the receiver user ID.
     *
     * @param to the receiver user ID
     */
    public void setTo(Long to) {
        this.to = to;
    }

    /**
     * Returns the current status of the friend request.
     *
     * @return the request status
     */
    public StatusCerere getStatus() {
        return status;
    }

    /**
     * Sets the status of the friend request.
     *
     * @param status the new request status
     */
    public void setStatus(StatusCerere status) {
        this.status = status;
    }

    /**
     * Returns the date and time when the friend request was sent.
     *
     * @return the request date and time
     */
    public LocalDateTime getDate() {
        return date;
    }

    /**
     * Sets the date and time of the friend request.
     *
     * @param date the request date and time
     */
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return "CererePrietenie{" +
                "id=" + id +
                ", from=" + from +
                ", to=" + to +
                ", status=" + status +
                ", date=" + date +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CererePrietenie that)) return false;
        if (!super.equals(o)) return false;
        return Objects.equals(from, that.from) &&
                Objects.equals(to, that.to) &&
                status == that.status &&
                Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), from, to, status, date);
    }
}