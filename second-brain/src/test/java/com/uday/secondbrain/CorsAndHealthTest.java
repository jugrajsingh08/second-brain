package com.uday.secondbrain;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Guards the two things a host like Render depends on: a health endpoint and
 * CORS for the separately deployed frontend.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.cors.allowed-origins=https://second-brain.vercel.app"
)
class CorsAndHealthTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void healthEndpointResponds() {
        ResponseEntity<String> response = restTemplate.getForEntity("/health", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("RUNNING");
    }

    @Test
    void preflightFromConfiguredFrontendOriginIsAllowed() {
        HttpHeaders headers = new HttpHeaders();
        headers.setOrigin("https://second-brain.vercel.app");
        headers.setAccessControlRequestMethod(HttpMethod.PUT);
        headers.setAccessControlRequestHeaders(java.util.List.of("content-type"));

        ResponseEntity<Void> response = restTemplate.exchange(
                "/notes/1", HttpMethod.OPTIONS, new HttpEntity<>(headers), Void.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getAccessControlAllowOrigin())
                .isEqualTo("https://second-brain.vercel.app");
    }

    @Test
    void preflightFromUnknownOriginIsRejected() {
        HttpHeaders headers = new HttpHeaders();
        headers.setOrigin("https://not-allowed.example.com");
        headers.setAccessControlRequestMethod(HttpMethod.GET);

        ResponseEntity<Void> response = restTemplate.exchange(
                "/notes", HttpMethod.OPTIONS, new HttpEntity<>(headers), Void.class);

        assertThat(response.getHeaders().getAccessControlAllowOrigin()).isNull();
    }
}
