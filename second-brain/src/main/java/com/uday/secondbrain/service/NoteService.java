package com.uday.secondbrain.service;

import java.util.Optional;
import java.util.List;

import com.uday.secondbrain.entity.Note;
import com.uday.secondbrain.entity.Tag;
import com.uday.secondbrain.repository.NoteRepository;
import com.uday.secondbrain.repository.TagRepository;
import com.uday.secondbrain.exception.NoteNotFoundException;
import com.uday.secondbrain.dto.CreateNoteRequest;
import com.uday.secondbrain.dto.UpdateNoteRequest;
import java.util.ArrayList;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.uday.secondbrain.dto.NoteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final TagRepository tagRepository;

    public NoteService(NoteRepository noteRepository,
                       TagRepository tagRepository) {
        this.noteRepository = noteRepository;
        this.tagRepository = tagRepository;
    }

    @Transactional
    public NoteResponse createNote(CreateNoteRequest request) {
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        note.setTags(resolveTags(request.getTagIds()));
        return new NoteResponse(noteRepository.save(note));
    }

    // Turns tag ids into entities. Unknown ids are rejected instead of being
    // silently dropped, so a bad request never saves a half-linked note.
    private List<Tag> resolveTags(List<Long> tagIds) {

        // Mutable empty list: Hibernate must be able to clear a managed collection.
        if (tagIds == null || tagIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> distinctIds = tagIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        List<Tag> tags = tagRepository.findAllById(distinctIds);

        if (tags.size() != distinctIds.size()) {
            List<Long> foundIds = tags.stream()
                    .map(Tag::getId)
                    .toList();

            List<Long> missingIds = distinctIds.stream()
                    .filter(tagId -> !foundIds.contains(tagId))
                    .toList();

            throw new IllegalArgumentException("Unknown tag id(s): " + missingIds);
        }

        return tags;
    }

    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    @Transactional
    public NoteResponse updateNote(Long id, UpdateNoteRequest request) {

        Optional<Note> existingNote =
                noteRepository.findById(id);

        if (existingNote.isPresent()) {

            Note foundNote = existingNote.get();

            foundNote.setTitle(request.getTitle());
            foundNote.setContent(request.getContent());

            // A null tagIds field means "tags not sent", so keep the current
            // associations. An empty list clears them.
            if (request.getTagIds() != null) {
                foundNote.setTags(resolveTags(request.getTagIds()));
            }

            return new NoteResponse(noteRepository.save(foundNote));
        }

        throw new NoteNotFoundException("Note not found");
    }

    public void deleteNote(Long id) {

        Optional<Note> existingNote =
                noteRepository.findById(id);

        if (existingNote.isPresent()) {

            noteRepository.deleteById(id);

        } else {

            throw new NoteNotFoundException("Note not found");
        }
    }

    @Transactional(readOnly = true)
    public List<NoteResponse> searchNotes(String keyword) {
        return noteRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCase(keyword, keyword)
                .stream()
                .map(NoteResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<NoteResponse> getAllNotes(Pageable pageable) {
        return noteRepository.findAll(pageable)
                .map(NoteResponse::new);
    }
}