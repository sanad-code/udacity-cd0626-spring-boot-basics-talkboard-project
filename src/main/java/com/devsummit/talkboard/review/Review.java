package com.devsummit.talkboard.review;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long submissionId;

    @Column(nullable = false)
    private Long reviewerId;

    @Column(nullable = false)
    private Integer noveltyScore;

    @Column(nullable = false)
    private Integer clarityScore;

    @Column(nullable = false)
    private Integer relevanceScore;

    @Column(length = 500)
    private String comment;

    @Column(nullable = false)
    private Instant submittedAt;

    protected Review() { }

    public Review(Long submissionId, Long reviewerId, Integer noveltyScore, Integer clarityScore, Integer relevanceScore, String comment) {
        this.submissionId = submissionId;
        this.reviewerId = reviewerId;
        this.noveltyScore = noveltyScore;
        this.clarityScore = clarityScore;
        this.relevanceScore = relevanceScore;
        this.comment = comment;
        this.submittedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getSubmissionId() { return submissionId; }
    public Long getReviewerId() { return reviewerId; }
    public Integer getNoveltyScore() { return noveltyScore; }
    public Integer getClarityScore() { return clarityScore; }
    public Integer getRelevanceScore() { return relevanceScore; }
    public String getComment() { return comment; }
    public Instant getSubmittedAt() { return submittedAt; }
}
