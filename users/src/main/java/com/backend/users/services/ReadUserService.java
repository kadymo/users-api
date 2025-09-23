package com.backend.users.services;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.exceptions.*;

@Service
public class ReadUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public ReadUserService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserDto> userDtos = users.stream()
                .map(userMapper::toUserDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(userDtos);
    }

    public ResponseEntity<UserDto> getUserById(String id) {
        Optional<User> userOptional = userRepository.findById(id);

        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("User not found with id: " + id);
        }

        User user = userOptional.get();
        UserDto userDto = userMapper.toUserDto(user);
        return ResponseEntity.ok(userDto);
    }

    public ResponseEntity<UserDto> getUserByName(String name) {
        Optional<User> userOptional = userRepository.findUserByUsername(name);

        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("User not found with name: " + name);
        }

        User user = userOptional.get();
        UserDto userDto = userMapper.toUserDto(user);
        return ResponseEntity.ok(userDto);
    }

    public ResponseEntity<UserDto> getUserByLogin(String login) {
        Optional<User> userOptional = userRepository.findUserByLogin(login);

        if (userOptional.isEmpty()) {
            throw new UserNotFoundException("User not found with login: " + login);
        }

        User user = userOptional.get();
        UserDto userDto = userMapper.toUserDto(user);
        return ResponseEntity.ok(userDto);
    }
}
