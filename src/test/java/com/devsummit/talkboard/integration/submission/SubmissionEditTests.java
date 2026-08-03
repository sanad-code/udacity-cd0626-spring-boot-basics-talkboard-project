package com.devsummit.talkboard.integration.submission;

import com.devsummit.talkboard.audit.AuditEntry;
import com.devsummit.talkboard.audit.AuditEntryRepository;
import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SubmissionEditTests {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired AuditEntryRepository auditEntryRepository;

    @Test
    @WithUserDetails("alice.speaker")
    void editFormForbiddenWhenSubmissionNotOwnedByCaller() throws Exception {
        mockMvc.perform(get("/submissions/7/edit"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("bob.speaker")
    void editPostHappyPathRedirectsWithFlashAndPersistsEdits() throws Exception {
        Submission before = submissionRepository.findById(7L).orElseThrow();
        String originalTitle = before.getTitle();
        Instant originalLastEditedAt = before.getLastEditedAt();
        long auditCountBefore = auditEntryRepository.findByTargetTypeAndTargetId("Submission", 7L).size();

        String newTitle = "Tales from the Trenches (revised)";
        String newAbstract = "Bob refines his post-mortem talk to focus on three specific outages and the runbook changes that followed.";

        mockMvc.perform(post("/submissions/7/edit")
                        .with(csrf())
                        .param("title", newTitle)
                        .param("abstractText", newAbstract)
                        .param("talkType", "TALK"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Submission updated."));

        Submission after = submissionRepository.findById(7L).orElseThrow();
        assertThat(after.getTitle()).isEqualTo(newTitle);
        assertThat(after.getTitle()).isNotEqualTo(originalTitle);
        assertThat(after.getAbstractText()).isEqualTo(newAbstract);
        assertThat(after.getStatus().name()).isEqualTo("WITHDRAWN");
        assertThat(after.getLastEditedAt()).isAfterOrEqualTo(originalLastEditedAt);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", 7L);
        assertThat(audits).hasSize((int) auditCountBefore + 1);
        assertThat(audits).anyMatch(e -> "bob.speaker".equals(e.getActor())
                && "SUBMISSION_EDITED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("bob.speaker")
    void editLockedByStatusSubmittedReturns403() throws Exception {
        mockMvc.perform(post("/submissions/4/edit")
                        .with(csrf())
                        .param("title", "Trying to edit while submitted")
                        .param("abstractText", "This should never persist because the SpEL guard blocks it.")
                        .param("talkType", "TALK"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/submissions/4/edit"))
                .andExpect(status().isForbidden());

        Submission after = submissionRepository.findById(4L).orElseThrow();
        assertThat(after.getTitle()).isEqualTo("Validation Deep Dive");
    }

    @Test
    @WithUserDetails("alice.speaker")
    void editLockedByStatusUnderReviewReturns403() throws Exception {
        mockMvc.perform(post("/submissions/1/edit")
                        .with(csrf())
                        .param("title", "Sneaky edit after promotion")
                        .param("abstractText", "Trying to mutate content after the Chair promoted the row.")
                        .param("talkType", "TALK"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/submissions/1/edit"))
                .andExpect(status().isForbidden());
    }
}
