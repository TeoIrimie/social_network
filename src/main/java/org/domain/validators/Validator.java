package org.domain.validators;
/**
 * Interface for validating entities.
 * @param <T> the type of the entity to be validated
 */

//lab7
@FunctionalInterface
public interface Validator<T> {

    /**
     * Validates the given entity.
     * @param entity the entity to be validated
     * @throws ValidationException if the entity is not valid
     */
    void validate(T entity) ;

    /**lab7
     * Composes two validators in sequence.
     * @param other the next validator to apply
     * @return a composed validator
     * @throws IllegalArgumentException if other is null
     */
    default Validator<T> andThen(Validator<T> other) {
        if (other == null) {
            throw new IllegalArgumentException("other validator must be not null");
        }
        return entity -> {
            this.validate(entity);//validarea curenta
            other.validate(entity);//daca prima true, face asta
        };
    }

}