package org.domain.validators;
import org.domain.Utilizator;
/**
 * Validator for Utilizator entities
 */
public class UtilizatorValidator implements Validator<Utilizator> {

    @Override
    public void validate(Utilizator u) {
        if (u == null)
            throw new ValidationException("Utilizatorul nu poate fi null!");

        StringBuilder errors = new StringBuilder();
        // ca o ciorna, ca un tab

        if (u.getId() != null && u.getId() <= 0)
            errors.append("ID invalid; ");//lipeste mesajul pe ciorna
        if (!esteNumeValid(u.getFirstName()))
            errors.append("Prenume invalid ");
        if (!esteNumeValid(u.getLastName()))
            errors.append("Nume invalid; ");

        if (!errors.isEmpty())
            throw new ValidationException(errors.toString().trim());
    }

    /**
     *
     * @param s - strin with name
     * @return falsse- name is null or not uppercase or blank
     */
    private static boolean esteNumeValid(String s) {
        return s != null && !s.isBlank() && Character.isUpperCase(s.charAt(0));
    }
}