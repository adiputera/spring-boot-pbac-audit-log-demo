package id.adiputera.demo.pbac.security;

/**
 * ThreadLocal storage for current active username during PBAC evaluation.
 *
 * @author Yusuf F. Adiputera
 */
public class UserContextHolder {

    private static final ThreadLocal<String> CURRENT_USER = new ThreadLocal<>();

    /**
     * Sets the current active username in thread context.
     *
     * @param username The active username.
     */
    public static void setCurrentUser(String username) {
        CURRENT_USER.set(username);
    }

    /**
     * Retrieves the current active username from thread context.
     *
     * @return The active username or null if not set.
     */
    public static String getCurrentUser() {
        return CURRENT_USER.get();
    }

    /**
     * Clears the current username from thread context.
     */
    public static void clear() {
        CURRENT_USER.remove();
    }
}
