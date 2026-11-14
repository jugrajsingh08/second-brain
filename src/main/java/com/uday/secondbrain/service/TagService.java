package com.uday.secondbrain.service;

import com.uday.secondbrain.entity.Tag;
import com.uday.secondbrain.repository.TagRepository;
import org.springframework.stereotype.Service;

@Service
public class TagService {

    private final TagRepository tagRepository; //->dependency

    public TagService(TagRepository tagRepository) {  //->Tagservice receives that.
        this.tagRepository = tagRepository; // stores injected dependency
    }

    public Tag createTag(Tag tag) {
        return tagRepository.save(tag);
    }
}