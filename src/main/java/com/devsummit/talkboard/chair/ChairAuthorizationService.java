package com.devsummit.talkboard.chair;

import com.devsummit.talkboard.ops.SubmissionNotFoundException;
import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import com.devsummit.talkboard.submission.SubmissionStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class ChairAuthorizationService {

    private final SubmissionRepository submissionRepository;

    public ChairAuthorizationService(SubmissionRepository submissionRepository) {
        this.submissionRepository = submissionRepository;
    }

    public boolean canPromote(Long submissionId, Authentication auth) {
        return statusOf(submissionId) == SubmissionStatus.SUBMITTED;
    }

    public boolean canAccept(Long submissionId, Authentication auth) {
        return statusOf(submissionId) == SubmissionStatus.UNDER_REVIEW;
    }

    public boolean canReject(Long submissionId, Authentication auth) {
        return statusOf(submissionId) == SubmissionStatus.UNDER_REVIEW;
    }

    private SubmissionStatus statusOf(Long submissionId) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        return s.getStatus();
    }
}
