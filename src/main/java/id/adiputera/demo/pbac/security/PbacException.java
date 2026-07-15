package id.adiputera.demo.pbac.security;

/**
 * Exception thrown when a user lacks required PBAC permissions.
 *
 * @author Yusuf F. Adiputera
 */
public class PbacException extends RuntimeException {

    /**
     * Constructs a new PbacException with message.
     *
     * @param message The error message detailing missing permission.
     */
    public PbacException(String message) {
        super(message);
    }
}
