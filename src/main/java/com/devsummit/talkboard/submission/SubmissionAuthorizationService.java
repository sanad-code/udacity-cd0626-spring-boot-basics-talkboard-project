package com.devsummit.talkboard.submission;

import com.devsummit.talkboard.ops.SubmissionNotFoundException;
import com.devsummit.talkboard.user.TalkBoardUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class SubmissionAuthorizationService {

    private final SubmissionRepository submissionRepository;

    public SubmissionAuthorizationService(SubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    public boolean canEdit(Long submissionId, Authentication auth) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        if (!ownerMatches(submission, auth)) {
            return false;
        }
        SubmissionStatus status = submission.getStatus();
        return status == SubmissionStatus.DRAFT || status == SubmissionStatus.WITHDRAWN;
    }

    public boolean canWithdraw(Long submissionId, Authentication auth) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        if (!ownerMatches(submission, auth)) {
            return false;
        }
        SubmissionStatus status = submission.getStatus();
        return status == SubmissionStatus.SUBMITTED || status == SubmissionStatus.UNDER_REVIEW;
    }

    public boolean canDelete(Long submissionId, Authentication auth) {
        Submission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        if (!ownerMatches(submission, auth)) {
            return false;
        }
        SubmissionStatus status = submission.getStatus();
        return status == SubmissionStatus.DRAFT || status == SubmissionStatus.WITHDRAWN;
    }

    private boolean ownerMatches(Submission submission, Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof TalkBoardUserDetails details)) {
            return false;
        }
        return Objects.equals(submission.getSpeakerId(), details.getId());
    }
}
