package com.malrang.careertinder.domain.posting;

import com.malrang.careertinder.domain.tag.Tag;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 공고 분석 결과의 태그별 행. 공고에 있는 태그 + 내가 싫어하는데 공고에 없는 태그 */
@Entity
@Table(name = "posting_analysis_tags")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PostingAnalysisTag {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id")
    private PostingAnalysis analysis;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id")
    private Tag tag;

    /** 공고에 있으면 true, 명시 없음이면 false */
    @Column(nullable = false)
    private boolean mentioned;

    /** 공고 원문의 근거 문장. 명시 없음이면 null */
    @Column(columnDefinition = "text")
    private String evidence;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MatchLevel matchLevel;
}
