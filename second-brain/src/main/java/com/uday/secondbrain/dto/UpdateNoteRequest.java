package com.uday.secondbrain.dto;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class UpdateNoteRequest {
    @NotBlank
    private String title;
    @NotBlank
    private String content;
    // null means "leave the existing tags alone", an empty list clears them.
    private List<Long> tagIds;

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

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }

}
