
package com.growfin.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest
class TaskmanagerApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void mainMethodShouldStartApplication() {
		assertDoesNotThrow(() ->
				TaskmanagerApplication.main(new String[]{})
		);
	}
}
