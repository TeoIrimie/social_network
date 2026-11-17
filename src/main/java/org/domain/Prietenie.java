package org.domain;

import java.time.LocalDateTime;

/**
 * Entitatea care reprezinta o relatie de prietenie intre doi utilizatori.
 */
public class Prietenie extends Entity<Tuple<Long, Long>> {
    private LocalDateTime date;


    /**
     * constructor for friendship
     * @param idUser1 - first user
     * @param idUser2 - second user
     */
    public Prietenie(Long idUser1, Long idUser2) {
        this.setId(new Tuple<>(idUser1, idUser2));
        this.date = LocalDateTime.now();
    }

    /**
     * getter for date
     * @return date
     */
    public LocalDateTime getDate() { return date; }

    /**
     * setter for date
     * @param date
     */
    public void setDate(LocalDateTime date) { this.date = date; }

    @Override
    public String toString() {
        return "Prietenie{" +
                "idUser1=" + getId().getLeft() +
                ", idUser2=" + getId().getRight() +
                ", date=" + date +
                '}';
    }
}