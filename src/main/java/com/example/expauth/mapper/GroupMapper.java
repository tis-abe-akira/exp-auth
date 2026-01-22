package com.example.expauth.mapper;

import com.example.expauth.domain.Group;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MyBatis mapper for Group operations.
 * Data filtering is applied automatically by DataAuthorizationInterceptor.
 */
@Mapper
public interface GroupMapper {

    /**
     * Find all groups.
     * Results are automatically filtered based on user role:
     * - ADMIN: sees all groups
     * - OWNER: sees only assigned groups
     * - DEVELOPER: sees no groups
     */
    List<Group> findAll();

    /**
     * Find group by ID.
     * Result is automatically filtered based on user permissions.
     */
    Group findById(@Param("id") Long id);
}
