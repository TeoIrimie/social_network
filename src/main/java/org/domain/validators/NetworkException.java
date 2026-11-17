package org.domain.validators;

/**
 * Exceptie aruncata pentru erori ce tin de logica retelei de socializare.
 */
public class NetworkException extends RuntimeException {

    /**
     *
     * @param message
     */
    public NetworkException(String message) {
        super(message);
    }
}