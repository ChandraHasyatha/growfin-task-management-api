package com.growfin.taskmanager.repository;

import com.growfin.taskmanager.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:userrepo;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldSaveAndFindUser() {
        User user = new User("Arun", "arun@example.com");

        User saved = userRepository.saveAndFlush(user);

        assertNotNull(saved.getId());
        assertEquals("Arun",
                userRepository.findById(saved.getId()).orElseThrow().getName());
    }

    @Test
    void shouldCheckEmailIgnoringCase() {
        userRepository.saveAndFlush(
                new User("Arun", "arun@example.com")
        );

        assertTrue(
                userRepository.existsByEmailIgnoreCase("ARUN@example.com")
        );
    }

    @Test
    void shouldReturnFalseForUnknownEmail() {
        assertFalse(
                userRepository.existsByEmailIgnoreCase("unknown@example.com")
        );
    }

    @Test
    void shouldDeleteUser() {
        User saved = userRepository.saveAndFlush(
                new User("Arun", "arun@example.com")
        );

        userRepository.delete(saved);
        userRepository.flush();

        assertFalse(userRepository.existsById(saved.getId()));
    }
}