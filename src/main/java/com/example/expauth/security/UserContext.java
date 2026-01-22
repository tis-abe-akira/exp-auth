package com.example.expauth.security;

/**
 * Thread-local storage for the current authenticated user.
 * Used by MyBatis interceptor to access user context during query execution.
 */
public class UserContext {

    private static final ThreadLocal<AuthenticatedUser> currentUser = new ThreadLocal<>();

    /**
     * Set the current authenticated user for this thread.
     */
    public static void setCurrentUser(AuthenticatedUser user) {
        currentUser.set(user);
    }

    /**
     * Get the current authenticated user for this thread.
     * 
     * @return the authenticated user, or null if not set
     */
    public static AuthenticatedUser getCurrentUser() {
        return currentUser.get();
    }

    /**
     * Clear the current user context.
     * Should be called after request processing to prevent memory leaks.
     */
    public static void clear() {
        currentUser.remove();
    }
}
