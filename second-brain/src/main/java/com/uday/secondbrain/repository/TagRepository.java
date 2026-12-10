package com.uday.secondbrain.repository;

import com.uday.secondbrain.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagRepository extends JpaRepository<Tag, Long> {

    // Case-insensitive duplicate check. Callers trim the name first.
    boolean existsByNameIgnoreCase(String name);
}