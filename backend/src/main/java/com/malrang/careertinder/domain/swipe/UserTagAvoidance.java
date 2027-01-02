package com.malrang.careertinder.domain.swipe;

import com.malrang.careertinder.domain.tag.Tag;
import com.malrang.careertinder.domain.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 현재 태그별 기피도(0 ~ 1) = 소거 결과 프로필 */
@Entity
@Table(name = "user_tag_avoidances",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "tag_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserTagAvoidance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id")
    private Tag tag;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal score;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
