package com.example.expauth.controller;

import com.example.expauth.domain.Repository;
import com.example.expauth.mapper.RepositoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Developer-level endpoints.
 * Requires ADMIN, OWNER, or DEVELOPER role to access.
 * Data is automatically filtered to show only repositories assigned to the
 * developer.
 */
@RestController
@RequestMapping("/api/developer")
@RequiredArgsConstructor
@Tag(name = "Developer", description = "Developer-level endpoints (any authenticated role)")
@SecurityRequirement(name = "X-User-Id")
public class DeveloperController {

    private final RepositoryMapper repositoryMapper;

    @GetMapping("/repositories")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'DEVELOPER')")
    @Operation(summary = "List accessible repositories", description = "Returns repositories accessible to the current user. "
            +
            "ADMIN sees all, OWNER sees group repositories, DEVELOPER sees only assigned repositories.")
    public List<Repository> getRepositories(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId) {
        // Data filtering is applied automatically by DataAuthorizationInterceptor
        return repositoryMapper.findAll();
    }

    @GetMapping("/repositories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'DEVELOPER')")
    @Operation(summary = "Get repository by ID", description = "Returns a specific repository if the user has access to it. "
            +
            "Returns 404 if the repository doesn't exist or user doesn't have access.")
    public ResponseEntity<Repository> getRepository(
            @Parameter(description = "User ID from API Gateway", required = true) @RequestHeader("X-User-Id") String userId,
            @Parameter(description = "Repository ID", required = true) @PathVariable Long id) {
        // Data filtering is applied automatically by DataAuthorizationInterceptor
        Repository repository = repositoryMapper.findById(id);

        if (repository == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(repository);
    }
}
