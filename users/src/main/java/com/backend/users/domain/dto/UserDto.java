package com.backend.users.domain.dto;

import com.backend.users.domain.enums.UserRole;
import lombok.*;
import jakarta.validation.constraints.Email;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "User data transfer object")
public class UserDto {
    @Schema(description = "Unique identifier of the user", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Username for login", example = "johndoe", required = true)
    private String username;

    @Email(message = "Email should be valid")
    @Schema(description = "Email address of the user", example = "john.doe@example.com", required = true)
    private String email;

    @Schema(description = "Password for authentication", example = "securePassword123", required = true)
    private String password;

    private List<UserRole> roles;
}