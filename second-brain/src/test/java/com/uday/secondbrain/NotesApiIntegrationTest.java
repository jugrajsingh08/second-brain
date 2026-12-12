package com.uday.secondbrain;

import com.fasterxml.jackson.databind.JsonNode;
import com.uday.secondbrain.repository.NoteRepository;
import com.uday.secondbrain.repository.TagRepository;
import org.junit.jupiter.api.BeforeEach;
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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NotesApiIntegrationTest {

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
    void createsTaggedNoteAndSupportsSearchAndPagination() {
        ResponseEntity<JsonNode> tagResponse = restTemplate.postForEntity(
                "/tags", Map.of("name", " Java "), JsonNode.class);

        assertThat(tagResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        long tagId = tagResponse.getBody().path("id").asLong();
        assertThat(tagResponse.getBody().path("name").asText()).isEqualTo("Java");

        ResponseEntity<JsonNode> noteResponse = restTemplate.postForEntity(
                "/notes",
                Map.of(
                        "title", "Spring Boot notes",
                        "content", "Controller, service and repository layers",
                        "tagIds", List.of(tagId)),
                JsonNode.class);

        assertThat(noteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(noteResponse.getBody().path("title").asText())
                .isEqualTo("Spring Boot notes");
        assertThat(noteResponse.getBody().path("tags").size()).isEqualTo(1);
        assertThat(noteResponse.getBody().path("tags").get(0).path("name").asText())
                .isEqualTo("Java");

        ResponseEntity<JsonNode> pageResponse = restTemplate.getForEntity(
                "/notes?page=0&size=1&sort=id,desc", JsonNode.class);

        assertThat(pageResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pageResponse.getBody().path("totalElements").asLong()).isEqualTo(1);
        assertThat(pageResponse.getBody().path("content").size()).isEqualTo(1);

        ResponseEntity<JsonNode> searchResponse = restTemplate.getForEntity(
                "/notes/search?keyword=Spring", JsonNode.class);

        assertThat(searchResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(searchResponse.getBody().size()).isEqualTo(1);
        assertThat(searchResponse.getBody().get(0).path("title").asText())
                .isEqualTo("Spring Boot notes");
    }

    @Test
    void searchesNoteContentCaseInsensitively() {
        restTemplate.postForEntity(
                "/notes",
                Map.of(
                        "title", "Meeting notes",
                        "content", "Review Hibernate performance",
                        "tagIds", List.of()),
                JsonNode.class);

        ResponseEntity<JsonNode> response = restTemplate.getForEntity(
                "/notes/search?keyword=HIBERNATE", JsonNode.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().size()).isEqualTo(1);
        assertThat(response.getBody().get(0).path("title").asText())
                .isEqualTo("Meeting notes");
    }

    @Test
    void rejectsBlankNotesAndUnknownTagIdsWithoutSaving() {
        ResponseEntity<String> blankNoteResponse = restTemplate.postForEntity(
                "/notes",
                Map.of("title", " ", "content", "This should fail"),
                String.class);

        assertThat(blankNoteResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<String> unknownTagResponse = restTemplate.postForEntity(
                "/notes",
                Map.of(
                        "title", "Invalid tag reference",
                        "content", "This note must not be saved",
                        "tagIds", List.of(999999L)),
                String.class);

        assertThat(unknownTagResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(noteRepository.count()).isZero();
    }

    @Test
    void rejectsDuplicateTagsIgnoringCaseAndWhitespace() {
        ResponseEntity<JsonNode> first = restTemplate.postForEntity(
                "/tags", Map.of("name", "Spring"), JsonNode.class);
        ResponseEntity<String> duplicate = restTemplate.postForEntity(
                "/tags", Map.of("name", " spring "), String.class);

        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(duplicate.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(tagRepository.count()).isEqualTo(1);
    }

    @Test
    void updateCanClearTagsAndDeleteNote() {
        JsonNode tag = restTemplate.postForObject(
                "/tags", Map.of("name", "Backend"), JsonNode.class);

        JsonNode note = restTemplate.postForObject(
                "/notes",
                Map.of(
                        "title", "Backend revision",
                        "content", "Revise JPA",
                        "tagIds", List.of(tag.path("id").asLong())),
                JsonNode.class);

        long noteId = note.path("id").asLong();

        ResponseEntity<JsonNode> updated = restTemplate.exchange(
                "/notes/" + noteId,
                HttpMethod.PUT,
                new HttpEntity<>(Map.of(
                        "title", "Backend revision",
                        "content", "Revise JPA and Hibernate",
                        "tagIds", List.of())),
                JsonNode.class);

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().path("tags").size()).isZero();
        assertThat(updated.getBody().path("content").asText())
                .isEqualTo("Revise JPA and Hibernate");

        ResponseEntity<Void> deleted = restTemplate.exchange(
                "/notes/" + noteId, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);

        assertThat(deleted.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertThat(noteRepository.count()).isZero();
    }

    @Test
    void returnsNotFoundWhenUpdatingOrDeletingMissingNote() {
        ResponseEntity<String> updateResponse = restTemplate.exchange(
                "/notes/987654",
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("title", "Missing", "content", "Missing")),
                String.class);

        ResponseEntity<String> deleteResponse = restTemplate.exchange(
                "/notes/987654", HttpMethod.DELETE, HttpEntity.EMPTY, String.class);

        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
