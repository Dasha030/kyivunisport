package ua.kpi.kyivunisport;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевірка на справжньому HTTP-сервері (MockMvc не проходить через /error): помилки повинні мати свій код,
 * а не перетворюватись на хибний 401. Регресійний тест на помилку, що ховала причини збоїв.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ErrorStatusTest {
    @Autowired TestRestTemplate rest;

    @Test
    void unknownPublicPathIsNotFoundNotUnauthorized() {
        ResponseEntity<String> response = rest.getForEntity("/api/public/does-not-exist", String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void brokenJsonIsBadRequestNotUnauthorized() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<String> response = rest.postForEntity("/api/auth/login", new HttpEntity<>("{broken", headers), String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).contains("message");
    }

    @Test
    void protectedEndpointStillRequiresLogin() {
        ResponseEntity<String> response = rest.getForEntity("/api/applications", String.class);
        assertThat(response.getStatusCode().value()).isEqualTo(401);
    }
}
