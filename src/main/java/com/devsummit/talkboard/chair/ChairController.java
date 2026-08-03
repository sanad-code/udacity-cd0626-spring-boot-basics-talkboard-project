package com.devsummit.talkboard.chair;

import com.devsummit.talkboard.review.Review;
import com.devsummit.talkboard.review.ReviewRepository;
import com.devsummit.talkboard.scoring.ScoringEngine;
import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import com.devsummit.talkboard.submission.SubmissionService;
import com.devsummit.talkboard.submission.SubmissionStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/chair")
@PreAuthorize("hasRole('CHAIR')")
public class ChairController {

    private final SubmissionRepository submissionRepository;
    private final ReviewRepository reviewRepository;
    private final ScoringEngine scoringEngine;
    private final SubmissionService submissionService;

    public ChairController(SubmissionRepository submissionRepository,
                           ReviewRepository reviewRepository,
                           ScoringEngine scoringEngine,
                           SubmissionService submissionService) {
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
        this.scoringEngine = scoringEngine;
        this.submissionService = submissionService;
    }

    @GetMapping
    public String dashboard(Model model) {
        List<Submission> submissions = submissionRepository.findByStatusIn(
                List.of(SubmissionStatus.SUBMITTED, SubmissionStatus.UNDER_REVIEW));
        Map<Long, Double> aggregates = new LinkedHashMap<>();
        for (Submission s : submissions) {
            List<Review> reviews = reviewRepository.findBySubmissionId(s.getId());
            aggregates.put(s.getId(), scoringEngine.scoreSubmission(reviews));
        }
        model.addAttribute("submissions", submissions);
        model.addAttribute("aggregates", aggregates);
        return "chair/dashboard";
    }

    @PostMapping("/{submissionId}/promote")
    @PreAuthorize("hasRole('CHAIR') and @chairAuthorizationService.canPromote(#submissionId, authentication)")
    public String promote(@PathVariable Long submissionId, RedirectAttributes redirectAttributes) {
        submissionService.promote(submissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Submission promoted to review.");
        return "redirect:/chair";
    }

    @PostMapping("/{submissionId}/accept")
    @PreAuthorize("hasRole('CHAIR') and @chairAuthorizationService.canAccept(#submissionId, authentication)")
    public String accept(@PathVariable Long submissionId, RedirectAttributes redirectAttributes) {
        submissionService.accept(submissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Submission accepted.");
        return "redirect:/chair";
    }

    @PostMapping("/{submissionId}/reject")
    @PreAuthorize("hasRole('CHAIR') and @chairAuthorizationService.canReject(#submissionId, authentication)")
    public String reject(@PathVariable Long submissionId, RedirectAttributes redirectAttributes) {
        submissionService.reject(submissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Submission rejected.");
        return "redirect:/chair";
    }

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException e, Model model) {
        model.addAttribute("message", e.getMessage());
        return "error/generic";
    }
}
