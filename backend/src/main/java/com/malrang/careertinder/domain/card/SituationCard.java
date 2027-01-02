package com.malrang.careertinder.domain.card;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 상황 카드 30장. 초기 데이터는 resources/seed/cards.sql */
@Entity
@Table(name = "situation_cards")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SituationCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String content;

    /** 대가 문구. 대가 카드가 아니면 null */
    @Column(length = 200)
    private String tradeoffText;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean isActive = true;
}
