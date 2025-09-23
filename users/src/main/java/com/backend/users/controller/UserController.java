package com.backend.users.controller;

import com.backend.users.domain.dto.UserDto;
import com.backend.users.services.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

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

        @Operation(summary = "Get all users", description = "Retrieves a list of all users in the system")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Successfully retrieved all users", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "500", description = "Internal server error")
        })
        @GetMapping
        @PreAuthorize("hasRole('ROLE_ADMIN')")
        public ResponseEntity<List<UserDto>> getAllUsers() {
                return readUserService.getAllUsers();
        }

        @Operation(summary = "Get user by ID", description = "Retrieves a specific user by their unique identifier")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "User found successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "404", description = "User not found"),
                        @ApiResponse(responseCode = "400", description = "Invalid ID format")
        })
        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
        public ResponseEntity<UserDto> getById(
                        @Parameter(description = "UUID of the user to be retrieved", required = true, example = "123e4567-e89b-12d3-a456-426614174000") @PathVariable String id) {
                return readUserService.getUserById(id);
        }

        @Operation(summary = "Get user by username", description = "Retrieves a user by their username")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "User found successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "404", description = "User not found")
        })
        @GetMapping("/username/{username}")
        @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
        public ResponseEntity<UserDto> getByName(
                        @Parameter(description = "Name of the user to be retrieved", required = true, example = "John Doe") @PathVariable String name) {
                return readUserService.getUserByName(name);
        }

        @Operation(summary = "Get user by email", description = "Retrieves a user by their email address")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "User found successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "404", description = "User not found")
        })
        @GetMapping("/email/{email}")
        @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
        public ResponseEntity<UserDto> getByLogin(
                        @Parameter(description = "Login of the user to be retrieved", required = true, example = "john.doe@example.com") @PathVariable String login) {
                return readUserService.getUserByLogin(login);
        }

        @Operation(summary = "Delete user by ID", description = "Deletes a specific user by their unique identifier")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "User deleted successfully"),
                        @ApiResponse(responseCode = "404", description = "User not found")
        })

        @DeleteMapping("/{id}")
        @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
        public ResponseEntity<Void> deleteUser(
                        @Parameter(description = "UUID of the user to be deleted", required = true, example = "123e4567-e89b-12d3-a456-426614174000") @PathVariable String id) {
                deleteService.delete(id);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Delete multiple users", description = "Deletes multiple users by their IDs")
        @ApiResponses({
                        @ApiResponse(responseCode = "204", description = "Users deleted successfully"),
                        @ApiResponse(responseCode = "400", description = "Invalid input")
        })

        @DeleteMapping("/batch")
        @PreAuthorize("hasRole('ROLE_ADMIN')")
        public ResponseEntity<Void> deleteMultipleUsers(
                        @Parameter(description = "List of user UUIDs to be deleted", required = true) @RequestBody List<String> ids) {
                deleteService.deleteMultiple(ids);
                return ResponseEntity.noContent().build();
        }

        @Operation(summary = "Update user completely", description = "Updates all fields of a user (PUT operation)")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "User updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "404", description = "User not found"),
                        @ApiResponse(responseCode = "400", description = "Invalid input"),
                        @ApiResponse(responseCode = "409", description = "Username or email already in use")
        })

        @PutMapping("/{id}")
        @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
        public ResponseEntity<UserDto> updateUser(
                        @Parameter(description = "UUID of the user to be updated", required = true, example = "123e4567-e89b-12d3-a456-426614174000") @PathVariable String id,
                        @Parameter(description = "Updated user object", required = true) @RequestBody UserDto userDto) {
                UserDto updatedUser = updateUserService.updateUser(id, userDto);
                return ResponseEntity.ok(updatedUser);
        }

        @Operation(summary = "Partially update user", description = "Updates specific fields of a user (PATCH operation)")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "User updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "404", description = "User not found"),
                        @ApiResponse(responseCode = "400", description = "Invalid input"),
                        @ApiResponse(responseCode = "409", description = "Username or email already in use")
        })

        @PatchMapping("/{id}")
        @PreAuthorize("hasAnyRole('ROLE_ADMIN', 'ROLE_USER')")
        public ResponseEntity<UserDto> partialUpdateUser(
                        @Parameter(description = "UUID of the user to be updated", required = true, example = "123e4567-e89b-12d3-a456-426614174000") @PathVariable String id,
                        @Parameter(description = "User object with fields to update", required = true) @RequestBody UserDto userDto) {
                UserDto updatedUser = updateUserService.updateUser(id, userDto);
                return ResponseEntity.ok(updatedUser);
        }

        @Operation(summary = "Update multiple users completely", description = "Updates all fields of multiple users (PUT operation)")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Users updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "400", description = "Invalid input")
        })

        @PutMapping("/batch")
        @PreAuthorize("hasRole('ROLE_ADMIN')")
        public ResponseEntity<List<UserDto>> updateAllUsers(
                        @Parameter(description = "List of user objects to be updated", required = true) @RequestBody List<UserDto> users) {
                List<UserDto> updatedUsers = updateUserService.updateAllUsers(users);
                return ResponseEntity.ok(updatedUsers);
        }

        @Operation(summary = "Partially update multiple users", description = "Updates specific fields of multiple users (PATCH operation)")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Users updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserDto.class))),
                        @ApiResponse(responseCode = "400", description = "Invalid input")
        })

        @PatchMapping("/batch")
        @PreAuthorize("hasRole('ROLE_ADMIN')")
        public ResponseEntity<List<UserDto>> partialUpdateAllUsers(
                        @Parameter(description = "List of user objects with fields to update", required = true) @RequestBody List<UserDto> users) {
                List<UserDto> updatedUsers = updateUserService.partialUpdateAllUsers(users);
                return ResponseEntity.ok(updatedUsers);
        }
}