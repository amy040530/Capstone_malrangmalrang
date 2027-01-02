package com.malrang.careertinder.domain.exploration;

import com.malrang.careertinder.domain.tag.Tag;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** 저장 당시의 태그별 기피도 */
@Entity
@Table(name = "exploration_avoidances",
        uniqueConstraints = @UniqueConstraint(columnNames = {"exploration_id", "tag_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExplorationAvoidance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exploration_id")
    private Exploration exploration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id")
    private Tag tag;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal score;
}
