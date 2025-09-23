package com.backend.users.domain.dto;

import com.backend.users.domain.enums.UserRole;
import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    private String id;

    @Schema(description = "Username for login", example = "johndoe", required = true)
    private String name;

    @Schema(description = "Email address of the user", example = "john.doe@example.com", required = true)
    private String login;

    @Schema(description = "Password for authentication", example = "securePassword123", required = true)
    private String password;

    @Builder.Default
    private List<UserRole> roles = List.of(UserRole.ROLE_USER);
}