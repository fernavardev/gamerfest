package com.example.gamerfest;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.mockito.Mockito.mockStatic;

@SpringBootTest
class GamerfestApplicationTests {

    @Test
    void contextLoads() {
    }

    @Test
    void deberiaInvocarSpringApplicationDesdeMain() {
        try (MockedStatic<SpringApplication> springApplication =
                     mockStatic(SpringApplication.class)) {
            springApplication.when(
                            () -> SpringApplication.run(
                                    GamerfestApplication.class,
                                    new String[] {}))
                    .thenReturn(null);

            GamerfestApplication.main(new String[] {});

            springApplication.verify(() -> SpringApplication.run(
                    GamerfestApplication.class,
                    new String[] {}));
        }
    }
}
