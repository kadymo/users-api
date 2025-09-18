package com.backend.users.service;

import com.backend.users.domain.mapper.UserMapper;
import com.backend.users.repository.UserRepository;
import com.backend.users.services.DeleteUserService;
import com.backend.users.exceptions.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.util.UUID;
import java.util.List;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class DeleteUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private DeleteUserService deleteUserService;

    @BeforeEach
    void setUp() {
        // Reset mocks before each test
        reset(userRepository, userMapper);
    }

    @Test
    void deleteUser_shouldDeleteUser_whenUserExists() {
        // Arrange
        UUID id = UUID.randomUUID();

        when(userRepository.existsById(id)).thenReturn(true);

        // Act
        deleteUserService.delete(id);

        // Assert
        verify(userRepository).existsById(id);
        verify(userRepository).deleteById(id);
    }

    @Test
    void deleteUser_shouldThrowException_whenUserDoesNotExist() {
        // Arrange
        UUID id = UUID.randomUUID();
        when(userRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class, () -> deleteUserService.delete(id));

        assertThat(exception.getMessage()).isEqualTo("User not found");
        verify(userRepository).existsById(id);
        verify(userRepository, never()).deleteById(id);
    }

    @Test
    void deleteMultipleUsers_shouldDeleteAllUsers_whenUsersExist() {
        // Arrange
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();
        UUID id3 = UUID.randomUUID();

        List<UUID> ids = List.of(id1, id2, id3);

        when(userRepository.existsById(id1)).thenReturn(true);
        when(userRepository.existsById(id2)).thenReturn(true);
        when(userRepository.existsById(id3)).thenReturn(true);

        // Act
        deleteUserService.deleteMultiple(ids);

        // Assert
        verify(userRepository).existsById(id1);
        verify(userRepository).existsById(id2);
        verify(userRepository).existsById(id3);
        verify(userRepository).deleteAllById(ids);
    }
}
