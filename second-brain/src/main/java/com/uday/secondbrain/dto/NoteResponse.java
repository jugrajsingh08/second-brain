package com.uday.secondbrain.dto;
import com.uday.secondbrain.entity.Note;
import com.uday.secondbrain.entity.Tag;

import java.util.List;
import java.util.ArrayList;

public class NoteResponse {
    private Long id;
    private String title;
    private String content;
    private List<Tag> tags;
    public NoteResponse(Note note) {
        this.id = note.getId();
        this.title = note.getTitle();
        this.content = note.getContent();
        this.tags = note.getTags() == null ? List.of() : new ArrayList<>(note.getTags());
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }
    public void setContent(String content) {
        this.content = content;
    }

    public List<Tag> getTags() {
        return tags;
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }



}
