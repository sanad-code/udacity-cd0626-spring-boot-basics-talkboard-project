package com.devsummit.talkboard.integration.submission;

import com.devsummit.talkboard.audit.AuditEntry;
import com.devsummit.talkboard.audit.AuditEntryRepository;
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
class SubmissionWithdrawTests {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired AuditEntryRepository auditEntryRepository;
    @Autowired UserDetailsService userDetailsService;

    @Test
    @WithUserDetails("alice.speaker")
    void withdrawHappyPathFlipsStatusAndWritesAuditAndFlashes() throws Exception {
        Submission before = submissionRepository.findById(1L).orElseThrow();
        Instant originalLastEditedAt = before.getLastEditedAt();
        long auditCountBefore = auditEntryRepository.findByTargetTypeAndTargetId("Submission", 1L).size();
        assertThat(before.getStatus().name()).isEqualTo("UNDER_REVIEW");

        mockMvc.perform(post("/submissions/1/withdraw").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Submission withdrawn."));

        Submission after = submissionRepository.findById(1L).orElseThrow();
        assertThat(after.getStatus().name()).isEqualTo("WITHDRAWN");
        assertThat(after.getLastEditedAt()).isAfterOrEqualTo(originalLastEditedAt);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", 1L);
        assertThat(audits).hasSize((int) auditCountBefore + 1);
        assertThat(audits).anyMatch(e -> "alice.speaker".equals(e.getActor())
                && "SUBMISSION_WITHDRAWN".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("bob.speaker")
    void withdrawNonOwnerForbidden() throws Exception {
        mockMvc.perform(post("/submissions/2/withdraw").with(csrf()))
                .andExpect(status().isForbidden());

        Submission after = submissionRepository.findById(2L).orElseThrow();
        assertThat(after.getStatus().name()).isEqualTo("UNDER_REVIEW");
    }

    @Test
    @WithUserDetails("alice.speaker")
    void withdrawnSubmissionDisappearsFromReviewerQueue() throws Exception {
        UserDetails carol = userDetailsService.loadUserByUsername("carol.reviewer");
        mockMvc.perform(get("/reviews/queue").with(user(carol)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Reactive Patterns with Project Reactor")));

        mockMvc.perform(post("/submissions/2/withdraw").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"));

        Submission after = submissionRepository.findById(2L).orElseThrow();
        assertThat(after.getStatus().name()).isEqualTo("WITHDRAWN");

        mockMvc.perform(get("/reviews/queue").with(user(carol)))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString("Reactive Patterns with Project Reactor"))));
    }
}
