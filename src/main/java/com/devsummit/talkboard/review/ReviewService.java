package com.devsummit.talkboard.review;

import com.devsummit.talkboard.ops.ReviewAlreadyExistsException;
import com.devsummit.talkboard.ops.SubmissionNotFoundException;
import com.devsummit.talkboard.submission.SubmissionRepository;
import com.devsummit.talkboard.user.CurrentUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SubmissionRepository submissionRepository;
    private final CurrentUserService currentUserService;

    public ReviewService(ReviewRepository reviewRepository,
                         SubmissionRepository submissionRepository,
                         CurrentUserService currentUserService) {
        this.reviewRepository = reviewRepository;
        this.submissionRepository = submissionRepository;
        this.currentUserService = currentUserService;
    }

    public List<Review> findByReviewerId(Long reviewerId) {
        return reviewRepository.findByReviewerIdOrderBySubmittedAtDesc(reviewerId);
    }

    // LEARNER_TODO (Step 6.2): Extend this @PreAuthorize to also evaluate the canReview rule you just implemented.
    //                          See SpeakerController.editForm for an example of @PreAuthorize with a SpEL bean call.
    @PreAuthorize("hasRole('REVIEWER') and @reviewAuthorizationService.canReview(#submissionId, authentication)")
    public Review submitReview(Long submissionId, ReviewForm form) {
        Long reviewerId = currentUserService.currentUserId().orElseThrow();
        submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        if (reviewRepository.existsBySubmissionIdAndReviewerId(submissionId, reviewerId)) {
            throw new ReviewAlreadyExistsException(submissionId, reviewerId);
        }
        Review r = new Review(submissionId, reviewerId, form.getNoveltyScore(),
                form.getClarityScore(), form.getRelevanceScore(), form.getComment());
        return reviewRepository.save(r);
    }
}
