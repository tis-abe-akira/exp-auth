package com.example.expauth.security;

import com.example.expauth.domain.User;
import com.example.expauth.mapper.UserMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Custom authentication filter that extracts X-User-Id header
 * and loads user details from the database.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserAuthenticationFilter extends OncePerRequestFilter {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final UserMapper userMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        try {
            String userId = request.getHeader(USER_ID_HEADER);

            if (userId != null && !userId.isEmpty()) {
                authenticateUser(userId);
            } else {
                log.debug("No {} header found in request", USER_ID_HEADER);
            }

            filterChain.doFilter(request, response);
        } finally {
            // Clean up thread-local context
            UserContext.clear();
            SecurityContextHolder.clearContext();
        }
    }

    private void authenticateUser(String userId) {
        log.debug("Authenticating user: {}", userId);

        // Load user from database
        User user = userMapper.findByUserId(userId);

        if (user == null) {
            log.warn("User not found: {}", userId);
            return;
        }

        // Load user's group and repository assignments
        List<Long> groupIds = userMapper.findGroupIdsByUserId(user.getId());
        List<Long> repositoryIds = userMapper.findRepositoryIdsByUserId(user.getId());

        user.setGroupIds(groupIds);
        user.setRepositoryIds(repositoryIds);

        // Create authenticated user
        AuthenticatedUser authenticatedUser = new AuthenticatedUser(user);

        // Set in Spring Security context
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                authenticatedUser,
                null,
                authenticatedUser.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Set in UserContext for MyBatis interceptor
        UserContext.setCurrentUser(authenticatedUser);

        log.debug("User authenticated: {} with role: {}", userId, user.getRole());
    }
}
