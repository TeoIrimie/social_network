package org.domain.validators;

public class RepositoryException extends RuntimeException {
    /**
     *
     * @param message
     */
    public RepositoryException(String message) {
        super(message);
    }

    /**
     *
     * @param message
     * @param cause
     */
    public RepositoryException(String message, Throwable cause) {
        super(message, cause); // Aici se face exception chaining
    }
}
