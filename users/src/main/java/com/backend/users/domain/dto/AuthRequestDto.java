package com.backend.users.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Authentication request data")
public class AuthRequestDto {
    @Schema(description = "User login/email", example = "john.doe@example.com", required = true)
    private String login;

    @Schema(description = "User password", example = "password123", required = true)
    private String password;
}