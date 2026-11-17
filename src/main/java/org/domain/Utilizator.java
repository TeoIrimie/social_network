package org.domain;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Utilizator al retelei de socializare, identificat printr-un ID de tip Long */
public class Utilizator extends Entity<Long> {
    private String firstName;
    private String lastName;
    private final List<Utilizator> friends = new ArrayList<>();


    /**
     * constructor
     * @param firstName //prenum
     * @param lastName //num
     */
    public Utilizator(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * getter firstname
     * @return
     */
    public String getFirstName() {
        return firstName;
    }
    //setter firstname
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * getter last name
     * @return
     */
    public String getLastName() {
        return lastName;
    }
    //setter lastname
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     *
     * @return list of friends
     */
    public List<Utilizator> getFriends() {
        return friends;
    }


    /**
     * Add a friend to the utilizator
     * @param u
     */
    public void addFriend(Utilizator u) {
        friends.add(u);
    }

    /**
     * removes a frirend from utilizator
     * @param u - removed friend
     */
    public void removeFriend(Utilizator u) {
        friends.remove(u);
    }

    @Override
    public String toString() {
        return "Utilizator{" +
                "id=" + id +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Utilizator that)) return false;

        if (!super.equals(o))
            return false;
        return Objects.equals(getFirstName(), that.getFirstName()) &&

                Objects.equals(getLastName(), that.getLastName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getFirstName(), getLastName());
    }
}
