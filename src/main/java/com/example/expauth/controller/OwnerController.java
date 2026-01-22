package com.example.expauth.controller;

import com.example.expauth.domain.Group;
import com.example.expauth.domain.Repository;
import com.example.expauth.mapper.GroupMapper;
import com.example.expauth.mapper.RepositoryMapper;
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
 * Owner-level endpoints.
 * Requires ADMIN or OWNER role to access.
 * Data is automatically filtered to show only groups/repositories within user's
 * assigned groups.
 */
@RestController
@RequestMapping("/api/owner")
@RequiredArgsConstructor
@Tag(name = "Owner", description = "Owner-level endpoints (ADMIN or OWNER role required)")
@SecurityRequirement(name = "X-User-Id")
public class OwnerController {

    private final GroupMapper groupMapper;
    private final RepositoryMapper repositoryMapper;

    @GetMapping("/groups")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "List accessible groups", description = "Returns groups accessible to the current user. " +
            "ADMIN sees all groups, OWNER sees only assigned groups.")
    public List<Group> getGroups(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId) {
        // Data filtering is applied automatically by DataAuthorizationInterceptor
        return groupMapper.findAll();
    }

    @GetMapping("/repositories")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "List accessible repositories", description = "Returns repositories accessible to the current user. "
            +
            "ADMIN sees all repositories, OWNER sees repositories in assigned groups.")
    public List<Repository> getRepositories(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId) {
        // Data filtering is applied automatically by DataAuthorizationInterceptor
        return repositoryMapper.findAll();
    }
}
