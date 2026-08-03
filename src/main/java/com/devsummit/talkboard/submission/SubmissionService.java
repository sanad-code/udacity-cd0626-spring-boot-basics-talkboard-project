package com.devsummit.talkboard.submission;

import com.devsummit.talkboard.ops.SubmissionNotFoundException;
import com.devsummit.talkboard.review.Review;
import com.devsummit.talkboard.review.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final ReviewRepository reviewRepository;

    public SubmissionService(SubmissionRepository submissionRepository,
                             ReviewRepository reviewRepository) {
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
    }

    public Submission save(Long speakerId, SubmissionForm form) {
        Submission s = new Submission(
                speakerId,
                form.getTitle(),
                form.getAbstractText(),
                form.getTalkType(),
                SubmissionStatus.SUBMITTED
        );
        return submissionRepository.save(s);
    }

    public List<Submission> findBySpeakerId(Long speakerId) {
        return submissionRepository.findBySpeakerIdOrderBySubmittedAtDesc(speakerId);
    }

    public Submission findById(Long submissionId) {
        return submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
    }

    public Submission edit(Long submissionId, SubmissionForm form) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        s.editContent(form.getTitle(), form.getAbstractText(), form.getTalkType());
        return submissionRepository.save(s);
    }

    public Submission withdraw(Long submissionId) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        s.setStatus(SubmissionStatus.WITHDRAWN);
        s.touchLastEdited();
        return submissionRepository.save(s);
    }

    public Submission saveAsDraft(Long speakerId, SubmissionForm form) {
        Submission s = new Submission(
                speakerId,
                form.getTitle(),
                form.getAbstractText(),
                form.getTalkType(),
                SubmissionStatus.DRAFT
        );
        return submissionRepository.save(s);
    }

    @Transactional
    public Submission submitForReview(Long submissionId) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        SubmissionStatus startingStatus = s.getStatus();
        if (startingStatus != SubmissionStatus.DRAFT && startingStatus != SubmissionStatus.WITHDRAWN) {
            throw new IllegalStateException(
                    "Submission " + submissionId + " cannot be submitted for review because its current Status is "
                            + startingStatus + ".");
        }
        if (startingStatus == SubmissionStatus.WITHDRAWN) {
            List<Review> stale = reviewRepository.findBySubmissionId(submissionId);
            if (!stale.isEmpty()) {
                reviewRepository.deleteAll(stale);
            }
        }
        s.setStatus(SubmissionStatus.SUBMITTED);
        s.touchLastEdited();
        return submissionRepository.save(s);
    }

    @Transactional
    public void delete(Long submissionId) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        List<Review> attached = reviewRepository.findBySubmissionId(submissionId);
        if (!attached.isEmpty()) {
            reviewRepository.deleteAll(attached);
        }
        submissionRepository.delete(s);
    }

    public Submission promote(Long submissionId) {
        return setStatus(submissionId, SubmissionStatus.UNDER_REVIEW);
    }

    public Submission accept(Long submissionId) {
        return setStatus(submissionId, SubmissionStatus.ACCEPTED);
    }

    public Submission reject(Long submissionId) {
        return setStatus(submissionId, SubmissionStatus.REJECTED);
    }

    private Submission setStatus(Long submissionId, SubmissionStatus newStatus) {
        Submission s = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        s.setStatus(newStatus);
        s.touchLastEdited();
        return submissionRepository.save(s);
    }
}
