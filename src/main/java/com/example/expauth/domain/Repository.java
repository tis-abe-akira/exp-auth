package com.example.expauth.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Repository entity representing code repositories.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Repository {
    private Long id;
    private Long groupId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
}
