package com.malrang.careertinder.domain.card;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SituationCardRepository extends JpaRepository<SituationCard, Long> {

    List<SituationCard> findAllByIsActiveTrueOrderByDisplayOrderAsc();
}
