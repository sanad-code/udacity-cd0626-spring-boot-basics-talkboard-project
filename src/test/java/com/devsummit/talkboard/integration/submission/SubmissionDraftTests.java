package com.devsummit.talkboard.integration.submission;

import com.devsummit.talkboard.audit.AuditEntry;
import com.devsummit.talkboard.audit.AuditEntryRepository;
import com.devsummit.talkboard.review.Review;
import com.devsummit.talkboard.review.ReviewRepository;
import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SubmissionDraftTests {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired AuditEntryRepository auditEntryRepository;
    @Autowired ReviewRepository reviewRepository;
    @Autowired UserDetailsService userDetailsService;

    @Test
    @WithUserDetails("alice.speaker")
    void saveAsDraftHappyPathPersistsDraftAndWritesAuditAndFlashes() throws Exception {
        long aliceDraftCountBefore = submissionRepository.findBySpeakerId(1L).stream()
                .filter(s -> s.getStatus().name().equals("DRAFT"))
                .count();

        mockMvc.perform(post("/submissions/drafts")
                        .with(csrf())
                        .param("title", "Spring Security Method Recipes (draft)")
                        .param("abstractText",
                                "An in-progress draft. Alice plans to flesh this out across the week and submit it later.")
                        .param("talkType", "TALK"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Draft saved."));

        List<Submission> aliceAfter = submissionRepository.findBySpeakerId(1L);
        long aliceDraftCountAfter = aliceAfter.stream()
                .filter(s -> s.getStatus().name().equals("DRAFT"))
                .count();
        assertThat(aliceDraftCountAfter).isEqualTo(aliceDraftCountBefore + 1);

        Submission newDraft = aliceAfter.stream()
                .filter(s -> "Spring Security Method Recipes (draft)".equals(s.getTitle()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Newly-saved Draft not found under alice"));
        assertThat(newDraft.getStatus().name()).isEqualTo("DRAFT");
        assertThat(newDraft.getSpeakerId()).isEqualTo(1L);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", newDraft.getId());
        assertThat(audits).anyMatch(e -> "alice.speaker".equals(e.getActor())
                && "SUBMISSION_SAVED_AS_DRAFT".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("alice.speaker")
    void draftVisibleToOwnerOnMineAndAbsentFromReviewerQueue() throws Exception {
        String draftTitle = "Reactive Composition Cookbook (draft)";
        mockMvc.perform(post("/submissions/drafts")
                        .with(csrf())
                        .param("title", draftTitle)
                        .param("abstractText",
                                "A working draft cookbook of common Project Reactor composition patterns. Not ready for review yet.")
                        .param("talkType", "WORKSHOP"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"));

        mockMvc.perform(get("/submissions/mine"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString(draftTitle)))
                .andExpect(content().string(containsString("badge--draft")))
                .andExpect(content().string(containsString("/submit\"")))
                .andExpect(content().string(containsString("/edit\"")));

        UserDetails carol = userDetailsService.loadUserByUsername("carol.reviewer");
        mockMvc.perform(get("/reviews/queue").with(user(carol)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(draftTitle))));
    }

    @Test
    @WithUserDetails("alice.speaker")
    void submitFromDraftHappyPathFlipsStatusAndWritesAuditAndFlashes() throws Exception {
        String draftTitle = "Method Security Deep Dive (draft)";
        mockMvc.perform(post("/submissions/drafts")
                        .with(csrf())
                        .param("title", draftTitle)
                        .param("abstractText",
                                "Alice's pre-submit working copy on method security. Will be promoted to SUBMITTED in the next request.")
                        .param("talkType", "TALK"))
                .andExpect(status().is3xxRedirection());

        Submission staged = submissionRepository.findBySpeakerId(1L).stream()
                .filter(s -> draftTitle.equals(s.getTitle()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Staged Draft not found"));
        assertThat(staged.getStatus().name()).isEqualTo("DRAFT");
        Long stagedId = staged.getId();
        Instant originalLastEditedAt = staged.getLastEditedAt();
        long auditCountBefore = auditEntryRepository.findByTargetTypeAndTargetId("Submission", stagedId).size();

        mockMvc.perform(post("/submissions/" + stagedId + "/submit").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Submission accepted."));

        Submission after = submissionRepository.findById(stagedId).orElseThrow();
        assertThat(after.getStatus().name()).isEqualTo("SUBMITTED");
        assertThat(after.getLastEditedAt()).isAfterOrEqualTo(originalLastEditedAt);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", stagedId);
        assertThat(audits).hasSize((int) auditCountBefore + 1);
        assertThat(audits).anyMatch(e -> "alice.speaker".equals(e.getActor())
                && "SUBMISSION_SUBMITTED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("bob.speaker")
    void resubmittingWithdrawnTalkClearsExistingReviews() throws Exception {
        Review stale = new Review(7L, 3L, 3, 3, 3, "Pre-resubmit feedback.");
        reviewRepository.save(stale);
        assertThat(reviewRepository.findBySubmissionId(7L)).isNotEmpty();

        mockMvc.perform(post("/submissions/7/submit").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Submission accepted."));

        Submission after = submissionRepository.findById(7L).orElseThrow();
        assertThat(after.getStatus().name()).isEqualTo("SUBMITTED");
        assertThat(reviewRepository.findBySubmissionId(7L)).isEmpty();
    }
}
