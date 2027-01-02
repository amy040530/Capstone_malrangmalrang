package com.malrang.careertinder.domain.tag;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 업무 특성 태그 16개. 초기 데이터는 resources/seed/tags.sql */
@Entity
@Table(name = "tags")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Tag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 시트의 tag_id. 예: WORK_REPEAT */
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TagCategory category;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(columnDefinition = "text")
    private String includeCriteria;

    @Column(columnDefinition = "text")
    private String excludeCriteria;

    @Column(columnDefinition = "text")
    private String examplePhrases;

    /** 공고에 이 조건이 없을 때 보여줄 면접 질문 */
    @Column(length = 200)
    private String interviewQuestion;

    @Column(nullable = false)
    private int displayOrder;
}
