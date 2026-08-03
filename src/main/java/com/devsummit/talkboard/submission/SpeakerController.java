package com.devsummit.talkboard.submission;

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

@Controller
@RequestMapping("/submissions")
public class SpeakerController {

    private final SubmissionService submissionService;
    private final CurrentUserService currentUserService;

    public SpeakerController(SubmissionService submissionService, CurrentUserService currentUserService) {
        this.submissionService = submissionService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('SPEAKER')")
    public String showForm(Model model) {
        model.addAttribute("submissionForm", new SubmissionForm());
        model.addAttribute("talkTypes", TalkType.values());
        return "submissions/new";
    }

    @PostMapping
    @PreAuthorize("hasRole('SPEAKER')")
    public String submit(@Valid @ModelAttribute("submissionForm") SubmissionForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // LEARNER_TODO (Step 4.3): Validate the form, persist the submission, and redirect on success.
        //                          See editSubmit(...) below for the validate-then-persist-then-redirect pattern.
        if (bindingResult.hasErrors()) {
            model.addAttribute("talkTypes", TalkType.values());
            return "submissions/new";
        }
        Long speakerId = currentUserService.currentUserId().orElseThrow();
        submissionService.save(speakerId, form);
        redirectAttributes.addFlashAttribute("successMessage", "Submission accepted.");
        return "redirect:/submissions/mine";
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('SPEAKER')")
    public String mySubmissions(Model model) {
        Long speakerId = currentUserService.currentUserId().orElseThrow();
        List<Submission> submissions = submissionService.findBySpeakerId(speakerId);
        model.addAttribute("submissions", submissions);
        return "submissions/mine";
    }

    @GetMapping("/{submissionId}/edit")
    @PreAuthorize("hasRole('SPEAKER') and @submissionAuthorizationService.canEdit(#submissionId, authentication)")
    public String editForm(@PathVariable Long submissionId, Model model) {
        Submission s = submissionService.findById(submissionId);
        SubmissionForm form = new SubmissionForm();
        form.setTitle(s.getTitle());
        form.setAbstractText(s.getAbstractText());
        form.setTalkType(s.getTalkType());
        model.addAttribute("submissionForm", form);
        model.addAttribute("submissionId", submissionId);
        model.addAttribute("talkTypes", TalkType.values());
        return "submissions/edit";
    }

    @PostMapping("/{submissionId}/edit")
    @PreAuthorize("hasRole('SPEAKER') and @submissionAuthorizationService.canEdit(#submissionId, authentication)")
    public String editSubmit(@PathVariable Long submissionId,
                             @Valid @ModelAttribute("submissionForm") SubmissionForm form,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("submissionId", submissionId);
            model.addAttribute("talkTypes", TalkType.values());
            return "submissions/edit";
        }
        submissionService.edit(submissionId, form);
        redirectAttributes.addFlashAttribute("successMessage", "Submission updated.");
        return "redirect:/submissions/mine";
    }

    @PostMapping("/{submissionId}/withdraw")
    @PreAuthorize("hasRole('SPEAKER') and @submissionAuthorizationService.canWithdraw(#submissionId, authentication)")
    public String withdraw(@PathVariable Long submissionId,
                           RedirectAttributes redirectAttributes) {
        submissionService.withdraw(submissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Submission withdrawn.");
        return "redirect:/submissions/mine";
    }

    @PostMapping("/drafts")
    @PreAuthorize("hasRole('SPEAKER')")
    public String saveDraft(@Valid @ModelAttribute("submissionForm") SubmissionForm form,
                            BindingResult bindingResult,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("talkTypes", TalkType.values());
            return "submissions/new";
        }
        Long speakerId = currentUserService.currentUserId().orElseThrow();
        submissionService.saveAsDraft(speakerId, form);
        redirectAttributes.addFlashAttribute("successMessage", "Draft saved.");
        return "redirect:/submissions/mine";
    }

    @PostMapping("/{submissionId}/submit")
    @PreAuthorize("hasRole('SPEAKER') and @submissionAuthorizationService.canEdit(#submissionId, authentication)")
    public String submitForReview(@PathVariable Long submissionId,
                                  RedirectAttributes redirectAttributes) {
        submissionService.submitForReview(submissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Submission accepted.");
        return "redirect:/submissions/mine";
    }

    @PostMapping("/{submissionId}/delete")
    @PreAuthorize("hasRole('SPEAKER') and @submissionAuthorizationService.canDelete(#submissionId, authentication)")
    public String delete(@PathVariable Long submissionId,
                         RedirectAttributes redirectAttributes) {
        submissionService.delete(submissionId);
        redirectAttributes.addFlashAttribute("successMessage", "Submission deleted.");
        return "redirect:/submissions/mine";
    }
}
