package com.backend.users.services;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.enums.UserRole;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.exceptions.*;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CreateUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public CreateUserService(UserRepository repository, UserMapper mapper, PasswordEncoder passwordEncoder) {
        this.userRepository = repository;
        this.userMapper = mapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserDto createUser(UserDto userDto) {
        if (userRepository.existsUserByUsername(userDto.getUsername())) {
            throw new UsernameExistsException("Username is already in use");
        }

        if (userRepository.existsUserByEmail(userDto.getEmail())) {
            throw new EmailExistsException("Email is already in use");
        }

        User newUser = User.builder()
                .email(userDto.getEmail())
                .username(userDto.getUsername())
                .password(passwordEncoder.encode(userDto.getPassword()))
                .roles(userDto.getRoles())
                .build();

        if (newUser.getRoles() == null || newUser.getRoles().isEmpty()) {
            newUser.setRoles(List.of(UserRole.ROLE_USER));
        }

        User savedUser = userRepository.save(newUser);
        UserDto dto = userMapper.toUserDto(savedUser);
        return dto;
    }

    @Transactional
    public List<UserDto> createMultipleUsers(List<UserDto> userDtos) {
        if (userDtos == null || userDtos.isEmpty()) {
            return new ArrayList<>();
        }

        List<UserDto> createdUsers = new ArrayList<>();

        // Validation

        for (UserDto userDto : userDtos) {

            if (userDto.getUsername() == null || userDto.getEmail() == null || userDto.getPassword() == null) {
                throw new InvalidFieldException("Attributes cannot be null");
            }

            if (userDto.getUsername().isBlank() || userDto.getEmail().isBlank() || userDto.getPassword().isBlank()) {
                throw new InvalidFieldException("Attributes cannot be blank");
            }

            if (userRepository.existsUserByUsername(userDto.getUsername())) {
                throw new UsernameExistsException("Username is already in use");
            }

            if (userRepository.existsUserByEmail(userDto.getEmail())) {
                throw new EmailExistsException("Email is already in use");
            }
        }

        // Persistence
        for (UserDto userDto : userDtos) {
            User newUser = User.builder()
                    .username(userDto.getUsername())
                    .email(userDto.getEmail())
                    .password(passwordEncoder.encode(userDto.getPassword()))
                    .build();

            createdUsers.add(userMapper.toUserDto(userRepository.save(newUser)));
        }

        return createdUsers;
    }

}
