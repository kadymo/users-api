package com.backend.users.controller;

import com.backend.users.services.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final DeleteUserService service;

    public UserController(DeleteUserService service) {
        this.service = service;
    }

    // DELETE URL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    // DELETES URL
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteMultipleUsers(@RequestBody List<UUID> ids) {
        service.deleteMultiple(ids);
        return ResponseEntity.noContent().build();
    }
}
