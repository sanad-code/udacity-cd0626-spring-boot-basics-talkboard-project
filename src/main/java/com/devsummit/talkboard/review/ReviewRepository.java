package com.devsummit.talkboard.review;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findBySubmissionId(Long submissionId);
    boolean existsBySubmissionIdAndReviewerId(Long submissionId, Long reviewerId);

    List<Review> findByReviewerIdOrderBySubmittedAtDesc(Long reviewerId);

    List<Review> findByReviewerId(Long reviewerId);
}
