package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class GamerfestApplicationTests {

	@Test
	void contextLoads() {
	}



    @Test
    void deberiaDelegarArranqueEnSpringApplication() {
        String[] args = {"--spring.profiles.active=test"};

        try (var spring = org.mockito.Mockito.mockStatic(
                org.springframework.boot.SpringApplication.class)) {

            GamerfestApplication.main(args);

            spring.verify(() ->
                    org.springframework.boot.SpringApplication.run(
                            GamerfestApplication.class, args));
        }
    }

}
