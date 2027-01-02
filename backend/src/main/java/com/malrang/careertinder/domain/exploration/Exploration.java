package com.malrang.careertinder.domain.exploration;

import com.malrang.careertinder.domain.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** 저장한 직무 탐색 기록 ("이 직무 저장하기"를 누를 때 생김) */
@Entity
@Table(name = "explorations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Exploration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    /** 탐색 적합도 = TOP 3 적합도 평균 */
    @Column(nullable = false)
    private int overallScore;

    /** 예: "피하고 싶은 조건: 외근·출장, 교대·주말 근무" */
    @Column(length = 200)
    private String summary;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime savedAt;
}
