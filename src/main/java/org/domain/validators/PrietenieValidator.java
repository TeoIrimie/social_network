package org.domain.validators;

import org.domain.Prietenie;

/**
 * Validator pentru entitatea Prietenie
 */
public class PrietenieValidator implements Validator<Prietenie> {

    @Override
    public void validate(Prietenie entity) {
        if (entity == null) {
            throw new ValidationException("Prietenia nu poate fi null!");
        }
        if (entity.getId() == null || entity.getId().getLeft() == null || entity.getId().getRight() == null) {
            throw new ValidationException("ID-urile prieteniei nu pot fi null!");
        }
        if (entity.getId().getLeft().equals(entity.getId().getRight())) {
            throw new ValidationException("Un utilizator nu poate fi prieten cu el insusi!");
        }
    }
}