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

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private CreateUserService createUserService;

    @Autowired
    private DeleteUserService deleteService;

    @Autowired
    private ReadUserService readUserService;

    @Autowired
    private UpdateUserService updateUserService;

    // GET all users
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        return readUserService.getAllUsers();
    }

    // GET user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserDto> getById(@PathVariable UUID id) {
        return readUserService.getUserById(id);
    }

    // GET user by username
    @GetMapping("/username/{username}")
    public ResponseEntity<UserDto> getByUsername(@PathVariable String username) {
        return readUserService.getUserByUsername(username);
    }

    // GET user by email
    @GetMapping("/email/{email}")
    public ResponseEntity<UserDto> getrByEmail(@PathVariable String email) {
        return readUserService.getUserByEmail(email);
    }

    // POST URL
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto user) {
        UserDto createdUser = createUserService.createUser(user);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/users/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    // DELETE URL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        deleteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // DELETES URL
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteMultipleUsers(@RequestBody List<UUID> ids) {
        deleteService.deleteMultiple(ids);
        return ResponseEntity.noContent().build();
    }

    // PUT and PATCH URLs
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable UUID id, @RequestBody UserDto userDto) {
        UserDto updatedUser = updateUserService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserDto> partialUpdateUser(@PathVariable UUID id, @RequestBody UserDto userDto) {
        UserDto updatedUser = updateUserService.updateUser(id, userDto);
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/batch")
    public ResponseEntity<List<UserDto>> updateAllUsers(
            @RequestBody List<UserDto> users) {
        List<UserDto> updatedUsers = updateUserService.updateAllUsers(users);
        return ResponseEntity.ok(updatedUsers);
    }

    @PatchMapping("/batch")
    public ResponseEntity<List<UserDto>> partialUpdateAllUsers(
            @RequestBody List<UserDto> users) {
        List<UserDto> updatedUsers = updateUserService.partialUpdateAllUsers(users);
        return ResponseEntity.ok(updatedUsers);
    }

}