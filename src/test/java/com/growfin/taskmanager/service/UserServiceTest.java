
package com.growfin.taskmanager.service;

import com.growfin.taskmanager.dto.UserRequest;
import com.growfin.taskmanager.dto.UserResponse;
import com.growfin.taskmanager.exception.BusinessRuleException;
import com.growfin.taskmanager.exception.DuplicateResourceException;
import com.growfin.taskmanager.exception.ResourceNotFoundException;
import com.growfin.taskmanager.model.TaskStatus;
import com.growfin.taskmanager.model.User;
import com.growfin.taskmanager.repository.TaskRepository;
import com.growfin.taskmanager.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Arun", "arun@example.com");
        user.setId(1);
    }

    @Test
    void shouldCreateUser() {
        UserRequest request =
                new UserRequest(" Arun ", " ARUN@EXAMPLE.COM ");

        when(userRepository.existsByEmailIgnoreCase("arun@example.com"))
                .thenReturn(false);

        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> {
                    User saved = invocation.getArgument(0);
                    saved.setId(1);
                    return saved;
                });

        UserResponse response = userService.createUser(request);

        assertEquals(1, response.id());
        assertEquals("Arun", response.name());
        assertEquals("arun@example.com", response.email());

        verify(userRepository).existsByEmailIgnoreCase("arun@example.com");
        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        UserRequest request =
                new UserRequest("Arun", "arun@example.com");

        when(userRepository.existsByEmailIgnoreCase("arun@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(request)
        );

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void shouldGetAllUsers() {
        when(userRepository.findAll(Sort.by("id")))
                .thenReturn(List.of(user));

        List<UserResponse> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("Arun", result.getFirst().name());
    }

    @Test
    void shouldGetUserById() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1);

        assertEquals(1, response.id());
        assertEquals("Arun", response.name());
    }

    @Test
    void shouldThrowExceptionWhenGettingUnknownUser() {
        when(userRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(99)
        );
    }

    @Test
    void shouldUpdateUser() {
        UserRequest request =
                new UserRequest("Arun Kumar", "ARUN@EXAMPLE.COM");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.updateUser(1, request);

        assertEquals("Arun Kumar", response.name());
        assertEquals("arun@example.com", response.email());

        verify(userRepository).saveAndFlush(user);
        verify(userRepository, never())
                .existsByEmailIgnoreCase(anyString());
    }

    @Test
    void shouldUpdateUserWithNewEmail() {
        UserRequest request =
                new UserRequest("Arun Kumar", "new@example.com");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByEmailIgnoreCase("new@example.com"))
                .thenReturn(false);

        when(userRepository.saveAndFlush(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.updateUser(1, request);

        assertEquals("Arun Kumar", response.name());
        assertEquals("new@example.com", response.email());

        verify(userRepository).existsByEmailIgnoreCase("new@example.com");
        verify(userRepository).saveAndFlush(user);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingToExistingEmail() {
        UserRequest request =
                new UserRequest("Arun Kumar", "other@example.com");

        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByEmailIgnoreCase("other@example.com"))
                .thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.updateUser(1, request)
        );

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void shouldDeleteUserWhenNoInProgressTasksExist() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(taskRepository.countByUser_IdAndStatus(
                1, TaskStatus.IN_PROGRESS))
                .thenReturn(0L);

        userService.deleteUser(1);

        verify(userRepository).delete(user);
    }

    @Test
    void shouldNotDeleteUserWhenInProgressTasksExist() {
        when(userRepository.findById(1))
                .thenReturn(Optional.of(user));

        when(taskRepository.countByUser_IdAndStatus(
                1, TaskStatus.IN_PROGRESS))
                .thenReturn(2L);

        assertThrows(
                BusinessRuleException.class,
                () -> userService.deleteUser(1)
        );

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenDeletingUnknownUser() {
        when(userRepository.findById(99))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(99)
        );

        verify(taskRepository, never())
                .countByUser_IdAndStatus(anyInt(), any());
    }
}
