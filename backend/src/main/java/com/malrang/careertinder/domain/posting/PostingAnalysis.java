package com.malrang.careertinder.domain.posting;

import com.malrang.careertinder.domain.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/** 공고 분석 기록. 분석할 때마다 생기고, "이 분석 저장하기"를 누르면 isSaved = true */
@Entity
@Table(name = "posting_analyses")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostingAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(length = 100)
    private String companyName;

    @Column(length = 100)
    private String jobTitle;

    /** 아래 셋은 AI가 공고에 적힌 그대로 뽑은 값. 없으면 null */
    @Column(length = 50)
    private String employmentType;

    @Column(length = 100)
    private String location;

    @Column(length = 100)
    private String career;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    /** 나와의 적합도 0 ~ 100. 공고에서 태그를 못 찾으면 null */
    private Integer matchScore;

    @Column(nullable = false)
    private boolean isSaved = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime savedAt;
}
