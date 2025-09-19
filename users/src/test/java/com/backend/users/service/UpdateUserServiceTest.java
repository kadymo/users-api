package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.services.UpdateUserService;
import com.backend.users.exceptions.UserNotFoundException;
import com.backend.users.exceptions.EmailExistsException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;
import java.util.Optional;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
public class UpdateUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UpdateUserService updateUserService;

    @BeforeEach
    void setUp() {
        reset(userRepository, userMapper);
    }

    @Test
    void updateUser_shouldThrowException_whenUserDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserDto userDto = UserDto.builder()
                .username("jvictorTest")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.empty());
        // when(userMapper.toUserDto(any(User.class))).thenReturn(userDto);

        // Act
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> updateUserService.updateUser(id, userDto));

        // Assert
        assertThat(exception.getMessage()).isEqualTo("User not found");
        verify(userRepository).findById(id);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_shouldUpdateUser_whenUserAlreadyExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserDto updateDto = UserDto.builder()
                .username("pessoatest")
                .email("pessoatest@email.com")
                .build();

        User existingUser = User.builder()
                .id(id)
                .username("pessoatest")
                .email("pessoa@email.com")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsUserByEmail("pessoatest@email.com")).thenReturn(false);
        when(userMapper.toUser(any(UserDto.class))).thenReturn(existingUser);

        // Act
        updateUserService.updateUser(id, updateDto);

        // Assert
        verify(userRepository).findById(id);
        verify(userRepository).existsUserByEmail("pessoatest@email.com");
        verify(userRepository).save(existingUser);
    }

    @Test
    void updateUser_shouldThrowException_whenEmailAlreadyExists() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserDto updateDto = UserDto.builder()
                .email("pessoatest@email.com")
                .build();

        User existingUser = User.builder()
                .id(id)
                .username("pessoatest")
                .email("victorpessoa@email.com")
                .build();

        when(userRepository.findById(id)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsUserByEmail("pessoatest@email.com")).thenReturn(true);

        // Act & Assert
        EmailExistsException exception = assertThrows(EmailExistsException.class,
                () -> updateUserService.updateUser(id, updateDto));

        assertThat(exception.getMessage()).isEqualTo("Email already exists");
        verify(userRepository).findById(id);
        verify(userRepository).existsUserByEmail("pessoatest@email.com");
        verify(userRepository, never()).save(any(User.class));
    }
}
