package com.example.expauth.mapper;

import com.example.expauth.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MyBatis mapper for User operations.
 */
@Mapper
public interface UserMapper {

    /**
     * Find user by userId (from X-User-Id header).
     */
    User findByUserId(@Param("userId") String userId);

    /**
     * Find all group IDs assigned to a user.
     */
    List<Long> findGroupIdsByUserId(@Param("userId") Long userId);

    /**
     * Find all repository IDs assigned to a user.
     */
    List<Long> findRepositoryIdsByUserId(@Param("userId") Long userId);

    /**
     * Find all users (admin only).
     */
    List<User> findAll();
}
