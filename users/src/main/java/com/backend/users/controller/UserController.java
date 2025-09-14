package com.backend.users.controller;

import com.backend.users.domain.dto.UserDto;
import com.backend.users.service.CreateUserService;
import com.backend.users.service.UpdateUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final CreateUserService createUserService;
    private final UpdateUserService updateUserService;

    public UserController(CreateUserService createUserService, UpdateUserService updateUserService) {
        this.createUserService = createUserService;
        this.updateUserService = updateUserService;
    }

    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto user) {
        UserDto createdUser = createUserService.createUser(user);

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/users/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();

        return ResponseEntity.created(location).body(createdUser);
    }

    @PostMapping("/all")
    public ResponseEntity<List<UserDto>> createUsers(@RequestBody List<UserDto> users) {
        List<UserDto> createdUsers = createUserService.createMultipleUsers(users);

        return ResponseEntity.ok(createdUsers);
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

    @PutMapping("/all")
    public ResponseEntity<List<UserDto>> updateAllUsers(
            @RequestBody List<UserDto> users) {
        List<UserDto> updatedUsers = updateUserService.updateAllUsers(users);
        return ResponseEntity.ok(updatedUsers);
    }
}
