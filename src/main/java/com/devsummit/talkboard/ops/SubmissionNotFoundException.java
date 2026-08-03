package com.devsummit.talkboard.ops;

public class SubmissionNotFoundException extends RuntimeException {
    public SubmissionNotFoundException(Long submissionId) {
        super("Submission not found: " + submissionId);
    }
}
