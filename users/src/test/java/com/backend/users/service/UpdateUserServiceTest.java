package com.backend.users.service;

import com.backend.users.domain.User;
import com.backend.users.domain.dto.UserDto;
import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.services.UpdateUserService;
import com.backend.users.exceptions.UserNotFoundException;
import com.backend.users.exceptions.InvalidFieldException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.UUID;
import java.util.Optional;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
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

        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> updateUserService.updateUser(id, userDto));

        assertThat(exception.getMessage()).isEqualTo("User not found");
        verify(userRepository).findById(id);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_shouldThrowException_whenNoFieldsToUpdate() {
        // Arrange
        UUID id = UUID.randomUUID();
        UserDto userDto = UserDto.builder().build();

        when(userRepository.findById(id)).thenReturn(Optional.of(new User()));

        // Act
        InvalidFieldException exception = assertThrows(InvalidFieldException.class,
                () -> updateUserService.updateUser(id, userDto));

        // Assert
        assertThat(exception.getMessage()).isEqualTo("No fields to update");
        verify(userRepository).findById(id);
        verify(userRepository, never()).save(any(User.class));
    }
}
