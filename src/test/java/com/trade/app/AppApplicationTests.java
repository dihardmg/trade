package com.trade.app;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Main application context test.
 * Verifies that the Spring application context loads successfully.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Application Context Tests")
class AppApplicationTests {

	@Test
	@DisplayName("Should load application context successfully")
	void contextLoads() {
		// This test verifies that the Spring application context
		// loads without any errors
	}

}
