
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
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
    }

    // 1. Create a new user
    public UserResponse createUser(UserRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException(
                    "A user with email " + email + " already exists");
        }
        User user = new User(request.name().trim(), email);
        return UserResponse.from(userRepository.saveAndFlush(user));
    }

    // 2. Get all users
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll(Sort.by("id")).stream()
                .map(UserResponse::from)
                .toList();
    }

    // 3. Get user by ID
    @Transactional(readOnly = true)
    public UserResponse getUserById(Integer id) {
        return UserResponse.from(findUserOrThrow(id));
    }

    // 4. Update an existing user
    public UserResponse updateUser(Integer id, UserRequest request) {
        User user = findUserOrThrow(id);
        String newEmail = normalizeEmail(request.email());
        boolean emailChanged = !user.getEmail().equalsIgnoreCase(newEmail);
        if (emailChanged && userRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException(
                    "A user with email " + newEmail + " already exists");
        }
        user.setName(request.name().trim());
        user.setEmail(newEmail);
        // saveAndFlush so updatedAt is set before building the response
        return UserResponse.from(userRepository.saveAndFlush(user));
    }

    // 5. Delete a user
    //    - Blocked (409) if the user has any task IN_PROGRESS
    //    - Otherwise the user and their TODO/DONE tasks are deleted (cascade)
    public void deleteUser(Integer id) {
        User user = findUserOrThrow(id);
        long inProgress = taskRepository.countByUser_IdAndStatus(id, TaskStatus.IN_PROGRESS);
        if (inProgress > 0) {
            throw new BusinessRuleException(
                    "Cannot delete user " + id + ": they have " + inProgress
                            + " task(s) IN_PROGRESS. Complete or reassign them first.");
        }
        userRepository.delete(user);
    }

    // 6. Find user or throw exception
    private User findUserOrThrow(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    // Store emails in lowercase so the unique constraint is case-insensitive
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

