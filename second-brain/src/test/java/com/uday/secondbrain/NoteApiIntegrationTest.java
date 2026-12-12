package com.uday.secondbrain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.uday.secondbrain.repository.NoteRepository;
import com.uday.secondbrain.repository.TagRepository;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises the public note and tag HTTP workflows against the in-memory H2
 * database configured under src/test/resources/application.properties.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NoteApiIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private TagRepository tagRepository;

    @BeforeEach
    void clearDatabase() {
        noteRepository.deleteAll();
        tagRepository.deleteAll();
    }

    @Test
    void noteCanBeCreatedTaggedSearchedUpdatedAndDeleted() {
        ResponseEntity<Map> tagResponse = restTemplate.postForEntity(
                "/tags", Map.of("name", "Java"), Map.class);

        assertThat(tagResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        Long tagId = ((Number) tagResponse.getBody().get("id")).longValue();

        ResponseEntity<Map> created = restTemplate.postForEntity(
                "/notes",
                Map.of(
                        "title", "Spring Boot fundamentals",
                        "content", "Notes about controllers and services",
                        "tagIds", List.of(tagId)),
                Map.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.OK);
        Long noteId = ((Number) created.getBody().get("id")).longValue();
        assertThat(created.getBody().get("title")).isEqualTo("Spring Boot fundamentals");
        assertThat((List<?>) created.getBody().get("tags")).hasSize(1);

        ResponseEntity<List> search = restTemplate.getForEntity(
                "/notes/search?keyword=Spring", List.class);
        assertThat(search.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(search.getBody()).hasSize(1);

        ResponseEntity<Map> updated = restTemplate.exchange(
                "/notes/" + noteId,
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "title", "Updated Spring notes",
                        "content", "Updated content",
                        "tagIds", List.of())),
                Map.class);

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().get("title")).isEqualTo("Updated Spring notes");
        assertThat((List<?>) updated.getBody().get("tags")).isEmpty();

        ResponseEntity<Void> deleted = restTemplate.exchange(
                "/notes/" + noteId, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);
        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<Map> page = restTemplate.getForEntity(
                "/notes?page=0&size=6&sort=id,desc", Map.class);
        assertThat(page.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) page.getBody().get("content")).isEmpty();
    }

    @Test
    void validationRejectsBlankNotesAndUnknownTagIds() {
        ResponseEntity<String> blankNote = restTemplate.postForEntity(
                "/notes",
                Map.of("title", " ", "content", " ", "tagIds", List.of()),
                String.class);
        assertThat(blankNote.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<String> unknownTag = restTemplate.postForEntity(
                "/notes",
                Map.of(
                        "title", "Valid title",
                        "content", "Valid content",
                        "tagIds", List.of(999999L)),
                String.class);
        assertThat(unknownTag.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void duplicateTagNamesAreRejectedCaseInsensitively() {
        ResponseEntity<Map> first = restTemplate.postForEntity(
                "/tags", Map.of("name", "Spring"), Map.class);
        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<String> duplicate = restTemplate.postForEntity(
                "/tags", Map.of("name", " spring "), String.class);
        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void notesEndpointReturnsRequestedPageSizeAndTotalCount() {
        restTemplate.postForEntity(
                "/notes",
                Map.of("title", "First note", "content", "First body", "tagIds", List.of()),
                Map.class);
        restTemplate.postForEntity(
                "/notes",
                Map.of("title", "Second note", "content", "Second body", "tagIds", List.of()),
                Map.class);

        ResponseEntity<Map> response = restTemplate.getForEntity(
                "/notes?page=0&size=1&sort=id,desc", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat((List<?>) response.getBody().get("content")).hasSize(1);
        assertThat(((Number) response.getBody().get("totalElements")).longValue()).isEqualTo(2);
        assertThat(((Number) response.getBody().get("totalPages")).longValue()).isEqualTo(2);
    }
}
