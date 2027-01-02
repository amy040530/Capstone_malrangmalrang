package com.malrang.careertinder.domain.exploration;

import com.malrang.careertinder.domain.job.Job;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 저장 당시의 TOP 3 */
@Entity
@Table(name = "exploration_jobs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"exploration_id", "ranking"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExplorationJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exploration_id")
    private Exploration exploration;

    /** 1 ~ 3 (rank는 DB 예약어와 겹칠 수 있어서 ranking으로 씀) */
    @Column(nullable = false)
    private int ranking;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "job_id")
    private Job job;

    @Column(nullable = false)
    private int fitScore;

    @Column(length = 200)
    private String reason;
}
