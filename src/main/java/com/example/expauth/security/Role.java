package com.example.expauth.security;

/**
 * Role enumeration defining the three authorization levels.
 */
public enum Role {
    /**
     * ADMIN: Full access to all resources and operations.
     */
    ADMIN,

    /**
     * OWNER: Access to all data within assigned groups.
     * Can perform operations on any repository within their groups.
     */
    OWNER,

    /**
     * DEVELOPER: Access only to specifically assigned repositories.
     * Limited to repositories they are explicitly assigned to.
     */
    DEVELOPER
}
