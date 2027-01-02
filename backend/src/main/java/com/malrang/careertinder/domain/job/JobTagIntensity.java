package com.malrang.careertinder.domain.job;

import com.malrang.careertinder.domain.tag.Tag;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 직무별 태그 강도. intensity가 null이면 "정보 없음" */
@Entity
@Table(name = "job_tag_intensities",
        uniqueConstraints = @UniqueConstraint(columnNames = {"job_id", "tag_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class JobTagIntensity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id")
    private Job job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_id")
    private Tag tag;

    /** 0 없음 / 1 가끔 / 2 자주 / 3 매우 자주 / null 정보 없음 */
    private Integer intensity;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private IntensitySource source;

    @Column(length = 500)
    private String sourceNote;
}
