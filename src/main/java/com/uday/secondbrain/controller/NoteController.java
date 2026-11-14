package com.uday.secondbrain.controller;
import com.uday.secondbrain.dto.UpdateNoteRequest;
import com.uday.secondbrain.entity.Note;
import com.uday.secondbrain.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.uday.secondbrain.dto.CreateNoteRequest;
import com.uday.secondbrain.dto.NoteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
public class NoteController {
    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping("/notes")
    public NoteResponse createNote(@Valid @RequestBody CreateNoteRequest request) {

        return new NoteResponse(noteService.createNote(request));    }

    @GetMapping("/notes")
    public Page<NoteResponse> getAllNotes(Pageable pageable) {
        return noteService.getAllNotes(pageable)
                .map(NoteResponse::new);
    }

    @PutMapping("/notes/{id}")
    public NoteResponse updateNote(@PathVariable Long id, @Valid @RequestBody UpdateNoteRequest request) {
        Note note = new Note();
        note.setTitle(request.getTitle());
        note.setContent(request.getContent());
        return new NoteResponse(noteService.updateNote(id, note));    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/notes/search")
    public List<NoteResponse> searchNotes(@RequestParam String keyword) {
        return noteService.searchByTitle(keyword)
                .stream()
                .map(NoteResponse::new)
                .toList();
    }
}

