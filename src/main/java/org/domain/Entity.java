package org.domain;

import java.io.Serializable;
import java.util.Objects;


/**
 * Clasa de baza pentru toate entitatile care au un identificator
 *
 * @param <ID> - tipul identificatorului entitatii
 */
public class Entity<ID> implements Serializable{

    private static final long serialVersionUID = 7331115341259248461L;

    protected ID id;

    /**
     * getter for id
     * @return id
     */
    public ID getId() {
        return id;
    }


    /**
     * setter for id
     * @param id - set id
     */
    public void setId(ID id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object o) { //un fel de ==, confirma ca am gasit ce cautam
        if (this == o) return true;
        if (!(o instanceof Entity<?> entity)) return false;
        return Objects.equals(id, entity.id);
    }

    @Override
    public int hashCode() { //ajuta programul,transform ID-ul intr-un nr unic
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Entity{id=" + id + '}';
    }
    //formatul clada->text
}
