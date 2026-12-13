package com.uday.secondbrain;

import com.uday.secondbrain.repository.NoteRepository;
import com.uday.secondbrain.repository.TagRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Confirms the production demo can be public without exposing write operations.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.demo.read-only=true"
)
class ReadOnlyDemoIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private TagRepository tagRepository;

    @Test
    void allowsReadsButRejectsEveryWriteMethod() {
        ResponseEntity<Map> health = restTemplate.getForEntity("/health", Map.class);
        ResponseEntity<Map> notes = restTemplate.getForEntity(
                "/notes?page=0&size=6&sort=id,desc", Map.class);
        ResponseEntity<List> tags = restTemplate.getForEntity("/tags", List.class);

        assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(notes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tags.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map<String, Object> noteBody = Map.of(
                "title", "Should not be created",
                "content", "The public demo is read-only",
                "tagIds", List.of()
        );

        ResponseEntity<Map> createNote = restTemplate.postForEntity("/notes", noteBody, Map.class);
        ResponseEntity<Map> createTag = restTemplate.postForEntity(
                "/tags", Map.of("name", "Should not be created"), Map.class);
        ResponseEntity<Map> updateNote = restTemplate.exchange(
                "/notes/1",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("title", "Changed", "content", "Changed")),
                Map.class
        );
        ResponseEntity<Void> deleteNote = restTemplate.exchange(
                "/notes/1", HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);

        assertThat(createNote.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(createTag.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(updateNote.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(deleteNote.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(createNote.getBody()).containsEntry(
                "message", "This public Second Brain demo is read-only. Create, update, and delete are disabled.");
        assertThat(noteRepository.count()).isZero();
        assertThat(tagRepository.count()).isZero();
    }
}
