package com.uday.secondbrain.dto;


import jakarta.validation.constraints.NotBlank;

import java.util.List;

public class CreateNoteRequest {

    @NotBlank
    private String title;
    @NotBlank
    private String content;
    private List<Long> tagIds;

    public String getTitle() {
        return title;
    } // gets title from DTO.
    public void setTitle(String title) {
        this.title = title;
    } // puts title into Entity.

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
