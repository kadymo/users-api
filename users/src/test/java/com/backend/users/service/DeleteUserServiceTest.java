package com.backend.users.service;

import com.backend.users.repository.UserRepository;
import com.backend.users.services.DeleteUserService;
import com.backend.users.exceptions.UserNotFoundException;

import org.springframework.boot.test.context.SpringBootTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringBootTest
@ExtendWith(MockitoExtension.class)
public class DeleteUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DeleteUserService deleteUserService;

    @Test
    void deleteUser_shouldThrowException_whenUserDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(userRepository.existsById(id)).thenReturn(false);

        // Act & Assert
        UserNotFoundException exception = assertThrows(UserNotFoundException.class,
                () -> deleteUserService.delete(id));

        assertThat(exception.getMessage()).isEqualTo("User not found with id: " + id);

        verify(userRepository).existsById(id);
        verify(userRepository, never()).deleteById(id);
    }

    @Test
    void deleteMultipleUsers_shouldDeleteAllUsers_whenListIsLarge() {
        // Arrange
        List<UUID> idList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            idList.add(UUID.randomUUID());
        }
        for (UUID id : idList) {
            when(userRepository.existsById(id)).thenReturn(true);
        }

        // Act
        deleteUserService.deleteMultiple(idList);

        // Assert
        for (UUID id : idList) {
            verify(userRepository).existsById(id);
        }
        verify(userRepository).deleteAllById(idList);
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
