package id.adiputera.demo.pbac.security;

/**
 * Exception thrown when authentication or token verification fails.
 *
 * @author Yusuf F. Adiputera
 */
public class AuthException extends RuntimeException {

    /**
     * Constructs a new AuthException with the specified message.
     *
     * @param message Detailed error message.
     */
    public AuthException(String message) {
        super(message);
    }
}
