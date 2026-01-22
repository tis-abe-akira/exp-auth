package com.example.expauth.security;

import com.example.expauth.domain.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Authenticated user implementation for Spring Security.
 * Contains user identity, role, and authorization scope (groups/repositories).
 */
@Getter
public class AuthenticatedUser implements UserDetails {

    private final Long id;
    private final String userId;
    private final String username;
    private final Role role;
    private final List<Long> groupIds;
    private final List<Long> repositoryIds;

    public AuthenticatedUser(User user) {
        this.id = user.getId();
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.role = user.getRole();
        this.groupIds = user.getGroupIds() != null ? user.getGroupIds() : Collections.emptyList();
        this.repositoryIds = user.getRepositoryIds() != null ? user.getRepositoryIds() : Collections.emptyList();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        // No password - authentication is handled by API Gateway
        return null;
    }

    @Override
    public String getUsername() {
        return userId;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    /**
     * Get display name for the user.
     */
    public String getDisplayName() {
        return username;
    }
}
