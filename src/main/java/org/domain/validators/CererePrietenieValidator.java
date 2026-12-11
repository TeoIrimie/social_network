package org.domain.validators;

import org.domain.CererePrietenie;

/**
 * Validator for CererePrietenie entities.
 */
public class CererePrietenieValidator implements Validator<CererePrietenie> {

    /**
     * Validates the given friend request entity.
     *
     * @param entity the friend request to validate
     * @throws ValidationException if the entity is null or has invalid fields
     */
    @Override
    public void validate(CererePrietenie entity) {
        if (entity == null) { //entity sa nu fie null
            throw new ValidationException("Cererea de prietenie nu poate fi null!");
        } //from si to sa nu fie null
        if (entity.getFrom() == null || entity.getTo() == null) {
            throw new ValidationException("ID-urile utilizatorilor nu pot fi null!");
        }// from sa nu fie egal cu to
        if (entity.getFrom().equals(entity.getTo())) {
            throw new ValidationException("Nu poti trimite o cerere de prietenie catre tine insuti!");
        }//status sa nu fie null
        if (entity.getStatus() == null) {
            throw new ValidationException("Statusul cererii nu poate fi null!");
        }//date sa nu fie null
        if (entity.getDate() == null) {
            throw new ValidationException("Data cererii nu poate fi null!");
        }
    }
}