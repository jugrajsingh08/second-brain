package com.uday.secondbrain.entity;
import jakarta.persistence.*;

import java.util.List;


@Entity //"Treat this Java class as something that should be mapped to a database table."
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id; // pk
    private String title;
    private String content;

    public void setId(Long id) {
        this.id = id;
    }
    public Long getId() {
        return id;}

    public void setTitle(String title) {
        this.title = title;
    }
    public String getTitle() {
        return title;
    }

    public void setContent(String content) {
        this.content = content;
    }
    public String getContent() {
        return content;
    }

    @ManyToMany
    @JoinTable(
            name = "note_tags",
            joinColumns = @JoinColumn(name = "note_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private List<Tag> tags;
    public List<Tag> getTags() {
        return tags;
    }

    public void setTags(List<Tag> tags) {
        this.tags = tags;
    }

}
