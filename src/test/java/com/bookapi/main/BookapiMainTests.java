package com.bookapi.main;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Verifies the Spring application context starts under the test profile. */
@SpringBootTest
@ActiveProfiles("test")
class BookapiMainTests {

	/** Ensures application configuration and beans load successfully. */
	@Test
	void contextLoads() {
	}

}
