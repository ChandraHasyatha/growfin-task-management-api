
package com.growfin.taskmanager.service;
import com.growfin.taskmanager.dto.*;
import com.growfin.taskmanager.exception.*;
import com.growfin.taskmanager.model.User;
import com.growfin.taskmanager.repository.*;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
@Service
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
        String email = request.email().trim();
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                    "A user with email " + email + " already exists"
            );
        }
        User user = new User(
                null,
                request.name().trim(),
                email
        );
        return UserResponse.from(userRepository.save(user));
    }
    // 2. Get all users
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .sorted(Comparator.comparing(User::getId))
                .map(UserResponse::from)
                .toList();
    }
    // 3. Get user by ID
    public UserResponse getUserById(Long id) {
        return UserResponse.from(findUserOrThrow(id));
    }
    // 4. Update an existing user
    public UserResponse updateUser(Long id, UserRequest request) {
        User user = findUserOrThrow(id);
        String newEmail = request.email().trim();
        boolean emailChanged =
                !user.getEmail().equalsIgnoreCase(newEmail);
        if (emailChanged && userRepository.existsByEmail(newEmail)) {
            throw new DuplicateResourceException(
                    "A user with email " + newEmail + " already exists"
            );
        }
        user.setName(request.name().trim());
        user.setEmail(newEmail);
        return UserResponse.from(userRepository.save(user));
    }
    // 5. Delete a user and their tasks
    public void deleteUser(Long id) {
        findUserOrThrow(id);
        taskRepository.deleteByUserId(id);
        userRepository.deleteById(id);
    }
    // 6. Find user or throw exception
    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User", id)
                );
    }
}
