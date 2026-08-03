package com.devsummit.talkboard.review;

import com.devsummit.talkboard.ops.SubmissionNotFoundException;
import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import com.devsummit.talkboard.submission.SubmissionStatus;
import com.devsummit.talkboard.user.TalkBoardUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

@Service
public class ReviewAuthorizationService {

    private static final Set<SubmissionStatus> REVIEWABLE_STATUSES =
            EnumSet.of(SubmissionStatus.SUBMITTED, SubmissionStatus.UNDER_REVIEW);

    private final SubmissionRepository submissionRepository;

    public ReviewAuthorizationService(SubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    // LEARNER_TODO (Step 6.1): Decide whether the current user is allowed to review this submission.
    //                          The submission must exist and be in a reviewable status;
    //                          the user must not be reviewing their own talk.
    //                          See SubmissionAuthorizationService.canWithdraw for the lookup + auth-check + status-check pattern.
    public boolean canReview(Long submissionId, Authentication auth) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        if (!REVIEWABLE_STATUSES.contains(submission.getStatus())) {
            return false;
        }
        if (auth == null || !(auth.getPrincipal() instanceof TalkBoardUserDetails userDetails)) {
            return false;
        }
        return !Objects.equals(submission.getSpeakerId(), userDetails.getId());
    }
}
