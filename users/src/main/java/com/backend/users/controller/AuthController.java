package com.backend.users.controller;

import com.backend.users.config.JwtUtil;
import com.backend.users.domain.dto.AuthRequestDto;
import com.backend.users.domain.dto.AuthResponseDto;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.services.CreateUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "APIs for user authentication and registration")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final CreateUserService createUserService;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, UserDetailsService userDetailsService, CreateUserService createUserService, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.createUserService = createUserService;
        this.jwtUtil = jwtUtil;
    }

    @Operation(
            summary = "User login",
            description = "Authenticates a user and returns a JWT token"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Login successful",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = AuthResponseDto.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Invalid credentials"
            )
    })
    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(
            @Parameter(description = "User credentials", required = true)
            @RequestBody AuthRequestDto requestDto) {

        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(requestDto.getLogin(), requestDto.getPassword()));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials"));
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(requestDto.getLogin());
        final String token = jwtUtil.generateToken(userDetails);

        AuthResponseDto response = new AuthResponseDto(userDetails.getUsername(), token);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Register new user",
            description = "Creates a new user account. Default role is ROLE_USER if not specified"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "User created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Username or login already exists"
            )
    })
    @PostMapping("/register")
    public ResponseEntity<UserDto> registerUser(
            @Parameter(description = "User details for registration", required = true)
            @RequestBody UserDto registerRequest) {

        UserDto registeredUser = createUserService.createUser(registerRequest);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/users/{id}")
                .buildAndExpand(registeredUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(registeredUser);
    }

    @Operation(
            summary = "Register multiple users",
            description = "Creates multiple user accounts. Requires ROLE_ADMIN permission"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Users created successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            ),
            @ApiResponse(
                    responseCode = "403",
                    description = "Access denied - requires ROLE_ADMIN"
            )
    })
    @PostMapping("/register/all")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<UserDto>> registerUsers(
            @Parameter(description = "List of user details for registration", required = true)
            @RequestBody List<UserDto> registersRequest) {

        List<UserDto> createdUsers = createUserService.createMultipleUsers(registersRequest);
        return ResponseEntity.ok(createdUsers);
    }
}
