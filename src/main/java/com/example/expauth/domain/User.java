package com.example.expauth.domain;

import com.example.expauth.security.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User entity representing application users.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String userId;
    private String username;
    private Role role;
    private LocalDateTime createdAt;

    // Transient fields populated from relationship tables
    private List<Long> groupIds;
    private List<Long> repositoryIds;
}
