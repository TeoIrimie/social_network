package org.domain.validators;

/**
 * cand entitatea nu e valida
 */
public class ValidationException extends RuntimeException {
    /**
     *
     * @param message
     */
    public ValidationException(String message) {
        super(message);
    }

    /**
     *
     * @param message
     * @param cause
     */
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    //eroare tehnica transmisa frumos : 12b - Long.parseLong("12b")- numberformatexception
    //message mesaj frumos si cause e eroare interna
}
