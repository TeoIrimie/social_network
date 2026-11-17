package org.domain;

import java.util.function.Predicate;
//fiecare metoda produce o regula de filtrare
//pot adauga oricand un filtru



/**
 * Search criteria for users (Predicate factory).
 * Utility class: cannot be instantiated.
 */
public final class CriteriiUtilizator {

    private CriteriiUtilizator() {
    }
    /**
     * Criterion for users whose first name starts with a specific prefix.
     * @param prefix the prefix to check against
     * @return a predicate checking if the first name starts with the prefix
     */
    public static Predicate<Utilizator> prenumeleIncepeCu(String prefix) {
        return u -> u.getFirstName() != null && u.getFirstName().startsWith(prefix);
    }

    /**
     * Criterion for users who have a specific last name.
     * @param nume the last name to match
     * @return a predicate checking if the last name equals the given value
     */
    public static Predicate<Utilizator> areNumele(String nume) {
        return u -> u.getLastName() != null && u.getLastName().equals(nume);
    }

    /**
     * Simple static method that can be used as a method reference (CriteriiUtilizator::faraPrieteni).
     * @param u the user to check
     * @return true if the user has no friends, false otherwise
     */
    public static boolean faraPrieteni(Utilizator u) {
        return u.getFriends().isEmpty();
    }
}