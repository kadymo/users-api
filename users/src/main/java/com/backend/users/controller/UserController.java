package com.backend.users.controller;

import com.backend.users.domain.dto.UserDto;
import com.backend.users.services.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    /**
     * Update user service.
     */
    private final UpdateUserService updateUserService;

    public UserController(UpdateUserService updateUserService) {
        this.updateUserService = updateUserService;
    }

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