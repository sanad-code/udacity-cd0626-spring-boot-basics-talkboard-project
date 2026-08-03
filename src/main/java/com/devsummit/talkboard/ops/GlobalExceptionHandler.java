package com.devsummit.talkboard.ops;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SubmissionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(SubmissionNotFoundException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/not-found";
    }

    // LEARNER_TODO (Step 7.1): Add a handler for ReviewAlreadyExistsException that renders "error/conflict".
    //                          See handleNotFound above for the handler annotations + signature pattern.
    @ExceptionHandler(ReviewAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleReviewAlreadyExists(ReviewAlreadyExistsException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/conflict";
    }

    // LEARNER_TODO (Step 7.2): Add a handler for InvalidConferenceConfigException that renders "error/config".
    //                          See handleNotFound above for the handler annotations + signature pattern.
    @ExceptionHandler(InvalidConferenceConfigException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleInvalidConferenceConfig(InvalidConferenceConfigException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/config";
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleIllegalState(IllegalStateException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/conflict";
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException e, Model model) {
        String message = (e.getMessage() != null && !e.getMessage().isBlank())
                ? e.getMessage()
                : "You do not have permission to perform this action.";
        model.addAttribute("message", message);
        return "error/forbidden";
    }
}
