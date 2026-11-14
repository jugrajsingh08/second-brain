package com.uday.secondbrain.service;

import java.util.Optional;
import java.util.List;

import com.uday.secondbrain.entity.Note;
import com.uday.secondbrain.entity.Tag;
import com.uday.secondbrain.repository.NoteRepository;
import com.uday.secondbrain.repository.TagRepository;
import com.uday.secondbrain.exception.NoteNotFoundException;
import com.uday.secondbrain.dto.CreateNoteRequest;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;


@Service
public class NoteService {

    private final NoteRepository noteRepository;
    private final TagRepository tagRepository;

    public NoteService(NoteRepository noteRepository,
                       TagRepository tagRepository) {
        this.noteRepository = noteRepository;
        this.tagRepository = tagRepository;
    }

    public Note createNote(CreateNoteRequest request) {
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());

        List<Tag> tags = request.getTagIds() == null
                ? List.of()
                : tagRepository.findAllById(request.getTagIds());

        note.setTags(tags);
        return noteRepository.save(note);
    }

    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    public Note updateNote(Long id, Note note) {

        Optional<Note> existingNote =
                noteRepository.findById(id);

        if (existingNote.isPresent()) {

            Note foundNote = existingNote.get();

            foundNote.setTitle(note.getTitle());
            foundNote.setContent(note.getContent());

            return noteRepository.save(foundNote);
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

    public List<Note> searchByTitle(String keyword) {
        return noteRepository.findByTitleContaining(keyword);
    }

    public Page<Note> getAllNotes(Pageable pageable) {
        return noteRepository.findAll(pageable);
    }
}