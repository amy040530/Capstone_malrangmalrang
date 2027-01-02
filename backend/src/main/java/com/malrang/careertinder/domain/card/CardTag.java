package com.malrang.careertinder.domain.card;

import com.malrang.careertinder.domain.tag.Tag;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 카드가 어떤 태그를 묻는지. 보통 카드 weight 1, 대가 카드 weight 2 */
@Entity
@Table(name = "card_tags",
        uniqueConstraints = @UniqueConstraint(columnNames = {"card_id", "tag_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CardTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id")
    private SituationCard card;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id")
    private Tag tag;

    @Column(nullable = false)
    private int weight = 1;
}
