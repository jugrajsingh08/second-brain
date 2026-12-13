package com.uday.secondbrain;

import com.fasterxml.jackson.databind.JsonNode;
import com.uday.secondbrain.entity.Note;
import com.uday.secondbrain.entity.Tag;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Public demo contract: reads work with Open Session in View disabled,
 * while every state-changing request is rejected by the backend.
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "app.demo.read-only=true",
                "spring.jpa.open-in-view=false"
        }
)
class ReadOnlyDemoIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private TagRepository tagRepository;

    private Long sampleNoteId;

    @BeforeEach
    void seedSampleWorkspace() {
        noteRepository.deleteAll();
        tagRepository.deleteAll();

        Tag java = new Tag();
        java.setName("Java");
        Tag savedTag = tagRepository.save(java);

        Note note = new Note();
        note.setTitle("Java Backend Revision");
        note.setContent("Spring Boot uses dependency injection and Spring Data JPA.");
        note.setTags(new ArrayList<>(List.of(savedTag)));
        sampleNoteId = noteRepository.save(note).getId();
    }

    @Test
    void servesNotesTagsAndSearchWithoutOpenSessionInView() {
        ResponseEntity<JsonNode> health = restTemplate.getForEntity("/health", JsonNode.class);
        ResponseEntity<JsonNode> notes = restTemplate.getForEntity(
                "/notes?page=0&size=6&sort=id,desc", JsonNode.class);
        ResponseEntity<JsonNode> tags = restTemplate.getForEntity("/tags", JsonNode.class);
        ResponseEntity<JsonNode> search = restTemplate.getForEntity(
                "/notes/search?keyword=dependency", JsonNode.class);

        assertThat(health.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(notes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(notes.getBody().path("totalElements").asLong()).isEqualTo(1);
        assertThat(notes.getBody().path("content").get(0).path("title").asText())
                .isEqualTo("Java Backend Revision");
        assertThat(notes.getBody().path("content").get(0).path("tags").get(0).path("name").asText())
                .isEqualTo("Java");
        assertThat(tags.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(tags.getBody().get(0).path("name").asText()).isEqualTo("Java");
        assertThat(search.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(search.getBody().get(0).path("title").asText()).isEqualTo("Java Backend Revision");
    }

    @Test
    void rejectsEveryWriteMethodAndPreservesTheSeededWorkspace() {
        Map<String, Object> noteBody = Map.of(
                "title", "Should not be created",
                "content", "The public demo is read-only",
                "tagIds", List.of()
        );

        ResponseEntity<Map> createNote = restTemplate.postForEntity("/notes", noteBody, Map.class);
        ResponseEntity<Map> createTag = restTemplate.postForEntity(
                "/tags", Map.of("name", "Should not be created"), Map.class);
        ResponseEntity<Map> updateNote = restTemplate.exchange(
                "/notes/" + sampleNoteId,
                HttpMethod.PUT,
                new HttpEntity<>(Map.of("title", "Changed", "content", "Changed")),
                Map.class
        );
        ResponseEntity<Void> deleteNote = restTemplate.exchange(
                "/notes/" + sampleNoteId, HttpMethod.DELETE, HttpEntity.EMPTY, Void.class);

        assertThat(createNote.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(createTag.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(updateNote.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(deleteNote.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(noteRepository.count()).isEqualTo(1);
        assertThat(tagRepository.count()).isEqualTo(1);
    }
}
