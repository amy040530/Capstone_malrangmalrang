package com.malrang.careertinder.domain.job;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 추천 대상 직무 20 ~ 30개 */
@Entity
@Table(name = "jobs")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    /** 직군 */
    @Column(length = 50)
    private String category;

    /** TOP 3 카드에 보여줄 한 줄 설명 */
    @Column(length = 200)
    private String summary;

    /** 정보 없음(NULL) 비율이 너무 높으면 false로 두고 추천에서 뺀다 */
    @Column(nullable = false)
    private boolean isActive = true;
}
