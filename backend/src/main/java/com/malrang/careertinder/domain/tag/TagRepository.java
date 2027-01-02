package com.malrang.careertinder.domain.tag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TagRepository extends JpaRepository<Tag, Long> {

    Optional<Tag> findByCode(String code);

    List<Tag> findAllByOrderByDisplayOrderAsc();
}
