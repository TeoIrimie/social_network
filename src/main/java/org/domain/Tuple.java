package org.domain;

import java.util.Objects;

/**
 * Clasa utilitara pentru a stoca o pereche de elemente.
 */
public class Tuple<E1, E2> {

    private E1 e1;
    private E2 e2;


    /**
     * constructor tuple
     * @param e1 - an element
     * @param e2 - the second element
     */
    public Tuple(E1 e1, E2 e2) {

        this.e1 = e1;
        this.e2 = e2;
    }

    /**
     *
     * @return first user
     */
    public E1 getLeft() { return e1; }

    /**
     *
     * @param e1
     */
    public void setLeft(E1 e1) { this.e1 = e1; }

    /**
     *
     * @return
     */
    public E2 getRight() { return e2; }

    /**
     *
     * @param e2
     */
    public void setRight(E2 e2) { this.e2 = e2; }

    @Override
    public String toString() {
        return " " + e1 + "," + e2;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Tuple<?, ?> that)) return false;
        return (Objects.equals(e1, that.e1) && Objects.equals(e2, that.e2)) ||
                (Objects.equals(e1, that.e2) && Objects.equals(e2, that.e1));
    }

    @Override
    public int hashCode() {

        return Objects.hashCode(e1) + Objects.hashCode(e2);
    }
}