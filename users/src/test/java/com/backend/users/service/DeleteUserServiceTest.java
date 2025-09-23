package com.backend.users.service;

import com.backend.users.repository.UserRepository;
import com.backend.users.services.DeleteUserService;
import com.backend.users.exceptions.UserNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
public class DeleteUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DeleteUserService deleteUserService;

    @Test
    void delete_shouldDeleteUser_whenUserExists() {
        // Arrange
        String id = UUID.randomUUID().toString();
        when(userRepository.existsById(id)).thenReturn(true);

        // Act
        deleteUserService.delete(id);

        // Assert
        verify(userRepository).existsById(id);
        verify(userRepository).deleteById(id);
        verifyNoMoreInteractions(userRepository);
    }

    @Test
    void deleteUser_shouldThrowException_whenUserDoesNotExist() {
        String id = UUID.randomUUID().toString();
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
        List<String> idList = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            idList.add(UUID.randomUUID().toString());
        }
        for (String id : idList) {
            when(userRepository.existsById(id)).thenReturn(true);
        }

        // Act
        deleteUserService.deleteMultiple(idList);

        // Assert
        for (String id : idList) {
            verify(userRepository).existsById(id);
        }
        verify(userRepository).deleteAllById(idList);
    }

    @Test
    void deleteMultipleUsers_shouldDeleteAllUsers_whenAllUsersExists() {
        // Arrange
        String id1 = UUID.randomUUID().toString();
        String id2 = UUID.randomUUID().toString();
        String id3 = UUID.randomUUID().toString();

        List<String> ids = List.of(id1, id2, id3);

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
