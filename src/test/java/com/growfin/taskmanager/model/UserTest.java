package com.growfin.taskmanager.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class UserTest {

    @Test
    void shouldGetTasks() {
        User user = new User("Arun", "arun@example.com");

        assertDoesNotThrow(user::getTasks);
    }
}