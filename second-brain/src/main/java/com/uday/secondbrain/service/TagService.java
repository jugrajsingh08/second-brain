package com.uday.secondbrain.service;

import com.uday.secondbrain.entity.Tag;
import com.uday.secondbrain.exception.DuplicateTagException;
import com.uday.secondbrain.repository.TagRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    public Tag createTag(Tag tag) {

        String name = tag.getName() == null ? "" : tag.getName().trim();

        if (name.isEmpty()) {
            throw new IllegalArgumentException("Tag name must not be blank");
        }

        // Duplicate check ignores surrounding spaces and letter case.
        // Existing duplicate rows are kept as-is so note_tags references stay valid.
        if (tagRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateTagException("Tag " + name + " already exists");
        }

        tag.setName(name);
        return tagRepository.save(tag);
    }

    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }
}