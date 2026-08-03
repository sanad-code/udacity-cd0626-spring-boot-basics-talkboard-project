package com.devsummit.talkboard.review;

import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import com.devsummit.talkboard.submission.SubmissionStatus;
import com.devsummit.talkboard.user.CurrentUserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/reviews")
public class ReviewerController {

    private final SubmissionRepository submissionRepository;
    private final ReviewService reviewService;
    private final ReviewRepository reviewRepository;
    private final CurrentUserService currentUserService;

    public ReviewerController(SubmissionRepository submissionRepository,
                              ReviewService reviewService,
                              ReviewRepository reviewRepository,
                              CurrentUserService currentUserService) {
        this.submissionRepository = submissionRepository;
        this.reviewService = reviewService;
        this.reviewRepository = reviewRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/queue")
    @PreAuthorize("hasRole('REVIEWER')")
    public String queue(Model model) {
        Long currentUserId = currentUserService.currentUserId().orElseThrow();

        List<Submission> submissions = submissionRepository.findByStatusIn(
                        List.of(SubmissionStatus.SUBMITTED, SubmissionStatus.UNDER_REVIEW)).stream()
                .filter(s -> !Objects.equals(s.getSpeakerId(), currentUserId))
                .toList();

        Set<Long> reviewedSubmissionIds = reviewRepository.findByReviewerId(currentUserId).stream()
                .map(Review::getSubmissionId)
                .collect(Collectors.toSet());

        model.addAttribute("submissions", submissions);
        model.addAttribute("reviewedSubmissionIds", reviewedSubmissionIds);
        return "reviewer/queue";
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('REVIEWER')")
    public String myReviews(Model model) {
        Long reviewerId = currentUserService.currentUserId().orElseThrow();
        List<Review> reviews = reviewService.findByReviewerId(reviewerId);
        var submissionsById = submissionRepository.findAllById(
                reviews.stream().map(Review::getSubmissionId).toList()
        ).stream().collect(Collectors.toMap(Submission::getId, s -> s));
        model.addAttribute("reviews", reviews);
        model.addAttribute("submissionsById", submissionsById);
        return "reviews/mine";
    }

    @GetMapping("/score/{submissionId}")
    @PreAuthorize("hasRole('REVIEWER') and @reviewAuthorizationService.canReview(#submissionId, authentication)")
    public String scoringForm(@PathVariable Long submissionId, Model model) {
        model.addAttribute("reviewForm", new ReviewForm());
        model.addAttribute("submissionId", submissionId);
        return "reviewer/scoring-form";
    }

    @PostMapping("/score/{submissionId}")
    public String submitScore(@PathVariable Long submissionId,
                              @Valid @ModelAttribute("reviewForm") ReviewForm form,
                              BindingResult bindingResult,
                              Model model,
                              RedirectAttributes redirectAttributes) {
        // LEARNER_TODO (Step 5.4): Validate the form, persist the review, and redirect on success.
        //                          See SpeakerController.editSubmit(...) for the validate-then-persist-then-redirect pattern.
        if (bindingResult.hasErrors()) {
            model.addAttribute("submissionId", submissionId);
            return "reviewer/scoring-form";
        }
        reviewService.submitReview(submissionId, form);
        redirectAttributes.addFlashAttribute("successMessage", "Review submitted.");
        return "redirect:/reviews/mine";
    }
}
