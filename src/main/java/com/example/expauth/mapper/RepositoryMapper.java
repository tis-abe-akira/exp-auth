package com.example.expauth.mapper;

import com.example.expauth.domain.Repository;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MyBatis mapper for Repository operations.
 * Data filtering is applied automatically by DataAuthorizationInterceptor.
 */
@Mapper
public interface RepositoryMapper {

    /**
     * Find all repositories.
     * Results are automatically filtered based on user role:
     * - ADMIN: sees all repositories
     * - OWNER: sees repositories in assigned groups
     * - DEVELOPER: sees only assigned repositories
     */
    List<Repository> findAll();

    /**
     * Find repository by ID.
     * Result is automatically filtered based on user permissions.
     */
    Repository findById(@Param("id") Long id);

    /**
     * Find repositories by group ID.
     * Results are automatically filtered based on user permissions.
     */
    List<Repository> findByGroupId(@Param("groupId") Long groupId);
}
