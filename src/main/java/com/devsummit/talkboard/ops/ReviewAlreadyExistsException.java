package com.devsummit.talkboard.ops;

public class ReviewAlreadyExistsException extends RuntimeException {
    public ReviewAlreadyExistsException(Long submissionId, Long reviewerId) {
        super("Reviewer " + reviewerId + " has already reviewed submission " + submissionId);
    }
}
