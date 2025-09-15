package com.backend.users.controller;

import com.backend.users.domain.dto.UserDto;
import com.backend.users.services.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/users")
@Tag(name = "User Management", description = "APIs for managing users")
public class UserController {

    @Autowired
    private CreateUserService createUserService;

    @Autowired
    private DeleteUserService deleteService;

    @Autowired
    private ReadUserService readUserService;

    @Autowired
    private UpdateUserService updateUserService;

    @Operation(
            summary = "Get all users",
            description = "Retrieves a list of all users in the system"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Successfully retrieved all users",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error"
            )
    })
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return readUserService.getAllUsers();
    }

    @Operation(
            summary = "Get user by ID",
            description = "Retrieves a specific user by their unique identifier"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User found successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid ID format"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(
            @Parameter(description = "UUID of the user to be retrieved", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        return readUserService.getUserById(id);
    }

    @Operation(
            summary = "Get user by username",
            description = "Retrieves a user by their username"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User found successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @GetMapping("/username/{username}")
    public ResponseEntity<UserDto> getByUsername(
            @Parameter(description = "Username of the user to be retrieved", required = true, example = "johndoe")
            @PathVariable String username) {
        return readUserService.getUserByUsername(username);
    }

    @Operation(
            summary = "Get user by email",
            description = "Retrieves a user by their email address"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User found successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getByEmail(
            @Parameter(description = "Email address of the user to be retrieved", required = true, example = "john.doe@example.com")
            @PathVariable String email) {
        return readUserService.getUserByEmail(email);
    }

    @Operation(
            summary = "Create a new user",
            description = "Creates a new user with the provided details"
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
                    description = "Invalid input or username/email already exists"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Username or email already in use"
            )
    })
    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @Parameter(description = "User object to be created", required = true)
            @RequestBody UserDto user) {
        UserDto createdUser = createUserService.createUser(user);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/users/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    @Operation(
            summary = "Delete user by ID",
            description = "Deletes a specific user by their unique identifier"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "User deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "UUID of the user to be deleted", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id) {
        deleteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Delete multiple users",
            description = "Deletes multiple users by their IDs"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Users deleted successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            )
    })
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteMultipleUsers(
            @Parameter(description = "List of user UUIDs to be deleted", required = true)
            @RequestBody List<UUID> ids) {
        deleteService.deleteMultiple(ids);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Update user completely",
            description = "Updates all fields of a user (PUT operation)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Username or email already in use"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @Parameter(description = "UUID of the user to be updated", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            @Parameter(description = "Updated user object", required = true)
            @RequestBody UserDto userDto) {
        UserDto updatedUser = updateUserService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(
            summary = "Partially update user",
            description = "Updates specific fields of a user (PATCH operation)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Username or email already in use"
            )
    })
    @PatchMapping("/{id}")
    public ResponseEntity<UserDto> partialUpdateUser(
            @Parameter(description = "UUID of the user to be updated", required = true, example = "123e4567-e89b-12d3-a456-426614174000")
            @PathVariable UUID id,
            @Parameter(description = "User object with fields to update", required = true)
            @RequestBody UserDto userDto) {
        UserDto updatedUser = updateUserService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @Operation(
            summary = "Update multiple users completely",
            description = "Updates all fields of multiple users (PUT operation)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Users updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            )
    })
    @PutMapping("/batch")
    public ResponseEntity<List<UserDto>> updateAllUsers(
            @Parameter(description = "List of user objects to be updated", required = true)
            @RequestBody List<UserDto> users) {
        List<UserDto> updatedUsers = updateUserService.updateAllUsers(users);
        return ResponseEntity.ok(updatedUsers);
    }

    @Operation(
            summary = "Partially update multiple users",
            description = "Updates specific fields of multiple users (PATCH operation)"
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Users updated successfully",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = UserDto.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid input"
            )
    })
    @PatchMapping("/batch")
    public ResponseEntity<List<UserDto>> partialUpdateAllUsers(
            @Parameter(description = "List of user objects with fields to update", required = true)
            @RequestBody List<UserDto> users) {
        List<UserDto> updatedUsers = updateUserService.partialUpdateAllUsers(users);
        return ResponseEntity.ok(updatedUsers);
    }
}