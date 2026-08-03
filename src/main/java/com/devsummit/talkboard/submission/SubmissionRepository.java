package com.devsummit.talkboard.submission;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Collection;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByStatus(SubmissionStatus status);
    List<Submission> findByStatusIn(Collection<SubmissionStatus> statuses);
    List<Submission> findBySpeakerId(Long speakerId);

    List<Submission> findBySpeakerIdOrderBySubmittedAtDesc(Long speakerId);
}
