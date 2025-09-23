package com.backend.users.service;

import com.backend.users.repository.UserRepository;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.exceptions.UserNotFoundException;
import com.backend.users.services.ReadUserService;
import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class ReadUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private ReadUserService readUserService;

    @BeforeEach
    void setUp() {
        reset(userRepository, userMapper);
    }

    @Test
    void getUserById_shouldReturnUser_whenUserExists() {
        // Arrange
        String id = UUID.randomUUID().toString();
        User user = User.builder()
                .id(id)
                .username("jvictor")
                .login("jvictorr@email.com")
                .password("jvictor123")
                .build();

        UserDto expectedUserDto = UserDto.builder()
                .id(id)
                .name(user.getUsername())
                .login(user.getLogin())
                .password(user.getPassword())
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(expectedUserDto);

        // Act
        ResponseEntity<UserDto> result = readUserService.getUserById(id);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).isNotNull();
        assertThat(result.getBody().getId()).isEqualTo(expectedUserDto.getId());
        assertThat(result.getBody().getName()).isEqualTo(expectedUserDto.getName());
        assertThat(result.getBody().getLogin()).isEqualTo(expectedUserDto.getLogin());

        verify(userRepository).findById(id);
        verify(userMapper).toUserDto(user);
    }

    @Test
    void getUserById_shouldThrowException_whenUserDoesNotExist() {
        // Arrange
        String id = UUID.randomUUID().toString();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> readUserService.getUserById(id));

        assertThat(exception.getMessage()).isEqualTo("User not found with id: " + id);

        verify(userRepository).findById(id);
        verify(userMapper, never()).toUserDto(any(User.class));
    }

    @Test
    void getUserByName_shouldReturnUser_whenUserExists() {
        // Arrange
        String name = "jvictor";
        User user = User.builder().id(UUID.randomUUID().toString()).username(name).login("jvictorr@email.com").build();
        UserDto expectedUserDto = UserDto.builder().id(user.getId()).name(user.getUsername()).login(user.getLogin()).build();

        when(userRepository.findUserByUsername(name)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(expectedUserDto);

        // Act
        ResponseEntity<UserDto> result = readUserService.getUserByName(name);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).isEqualTo(expectedUserDto);

        verify(userRepository).findUserByUsername(name);
        verify(userMapper).toUserDto(user);
    }

    @Test
    void getUserByLogin_shouldReturnUser_whenUserExists() {
        // Arrange
        String login = "jvictorr@email.com";
        User user = User.builder().id(UUID.randomUUID().toString()).username("jvictor").login(login).build();
        UserDto expectedUserDto = UserDto.builder().id(user.getId()).name(user.getUsername()).login(user.getLogin()).build();

        when(userRepository.findUserByLogin(login)).thenReturn(Optional.of(user));
        when(userMapper.toUserDto(user)).thenReturn(expectedUserDto);

        // Act
        ResponseEntity<UserDto> result = readUserService.getUserByLogin(login);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatusCode().value()).isEqualTo(200);
        assertThat(result.getBody()).isEqualTo(expectedUserDto);

        verify(userRepository).findUserByLogin(login);
        verify(userMapper).toUserDto(user);
    }
}