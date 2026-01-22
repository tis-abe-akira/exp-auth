package com.example.expauth.controller;

import com.example.expauth.domain.Group;
import com.example.expauth.domain.Repository;
import com.example.expauth.domain.User;
import com.example.expauth.mapper.GroupMapper;
import com.example.expauth.mapper.RepositoryMapper;
import com.example.expauth.mapper.UserMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Admin-only endpoints.
 * Requires ADMIN role to access.
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Admin-only endpoints (ADMIN role required)")
@SecurityRequirement(name = "X-User-Id")
public class AdminController {

    private final UserMapper userMapper;
    private final GroupMapper groupMapper;
    private final RepositoryMapper repositoryMapper;

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all users", description = "Returns all users in the system. Only accessible by ADMIN role.")
    public List<User> getAllUsers(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId) {
        return userMapper.findAll();
    }

    @GetMapping("/groups")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all groups", description = "Returns all groups without filtering. Only accessible by ADMIN role.")
    public List<Group> getAllGroups(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId) {
        // ADMIN sees all groups (no filtering by interceptor)
        return groupMapper.findAll();
    }

    @GetMapping("/repositories")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all repositories", description = "Returns all repositories without filtering. Only accessible by ADMIN role.")
    public List<Repository> getAllRepositories(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId) {
        // ADMIN sees all repositories (no filtering by interceptor)
        return repositoryMapper.findAll();
    }
}
