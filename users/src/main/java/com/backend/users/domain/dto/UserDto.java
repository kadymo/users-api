package com.backend.users.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.Email;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private UUID id;
    private String username;

    @Email(message = "Email should be valid")
    private String email;

    private String password;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}