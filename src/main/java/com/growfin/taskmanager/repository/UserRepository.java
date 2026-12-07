package com.growfin.taskmanager.repository;
import com.growfin.taskmanager.model.User;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
@Repository
public class UserRepository {
    private final Map<Long, User> users = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);
    public synchronized User save(User user) {
        if (user.getId() == null) {
            user.setId(idGenerator.incrementAndGet());
        }
        users.put(user.getId(), user);
        return user;
    }
    public synchronized Optional<User> findById(Long id) {
        return Optional.ofNullable(users.get(id));
    }
    public synchronized List<User> findAll() {
        return new ArrayList<>(users.values());
    }
    public synchronized boolean existsById(Long id) {
        return users.containsKey(id);
    }
    public synchronized boolean existsByEmail(String email) {
        return users.values().stream()
                .anyMatch(user -> user.getEmail().equalsIgnoreCase(email));
    }
    public synchronized void deleteById(Long id) {
        users.remove(id);
    }
}