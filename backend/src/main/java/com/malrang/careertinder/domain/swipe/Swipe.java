package com.malrang.careertinder.domain.swipe;

import com.malrang.careertinder.domain.card.SituationCard;
import com.malrang.careertinder.domain.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/** 카드별 스와이프 결과. (user, card)당 1줄이라 다시 넘기면 덮어쓴다 */
@Entity
@Table(name = "swipes",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "card_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Swipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "card_id")
    private SituationCard card;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private SwipeDirection direction;

    @UpdateTimestamp
    private LocalDateTime swipedAt;
}
