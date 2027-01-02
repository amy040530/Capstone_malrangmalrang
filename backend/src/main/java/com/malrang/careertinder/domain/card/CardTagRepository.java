package com.malrang.careertinder.domain.card;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardTagRepository extends JpaRepository<CardTag, Long> {

    /** 카드와 태그를 한 번에 같이 불러온다 (N+1 방지) */
    @Override
    @EntityGraph(attributePaths = {"card", "tag"})
    List<CardTag> findAll();
}
