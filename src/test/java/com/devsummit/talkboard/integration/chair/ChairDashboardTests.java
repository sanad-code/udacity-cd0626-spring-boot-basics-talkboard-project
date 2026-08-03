package com.devsummit.talkboard.integration.chair;

import com.devsummit.talkboard.audit.AuditEntry;
import com.devsummit.talkboard.audit.AuditEntryRepository;
import com.devsummit.talkboard.submission.Submission;
import com.devsummit.talkboard.submission.SubmissionRepository;
import com.devsummit.talkboard.submission.SubmissionStatus;
import com.devsummit.talkboard.submission.TalkType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChairDashboardTests {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired AuditEntryRepository auditEntryRepository;

    private Submission stageRow(Long speakerId, SubmissionStatus status) {
        Submission s = new Submission(speakerId, "Chair-flow stage", "Stage abstract for chair tests.", TalkType.TALK, status);
        return submissionRepository.save(s);
    }

    @Test
    @WithUserDetails("eve.chair")
    void promoteHappyPathFlipsStatusAndWritesAudit() throws Exception {
        Submission staged = stageRow(1L, SubmissionStatus.SUBMITTED);
        Long id = staged.getId();
        long auditCountBefore = auditEntryRepository.findByTargetTypeAndTargetId("Submission", id).size();

        mockMvc.perform(post("/chair/" + id + "/promote").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chair"))
                .andExpect(flash().attribute("successMessage", "Submission promoted to review."));

        assertThat(submissionRepository.findById(id).orElseThrow().getStatus())
                .isEqualTo(SubmissionStatus.UNDER_REVIEW);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", id);
        assertThat(audits).hasSize((int) auditCountBefore + 1);
        assertThat(audits).anyMatch(e -> "eve.chair".equals(e.getActor())
                && "SUBMISSION_PROMOTED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("eve.chair")
    void acceptHappyPathFlipsStatusAndWritesAudit() throws Exception {
        Submission staged = stageRow(1L, SubmissionStatus.UNDER_REVIEW);
        Long id = staged.getId();

        mockMvc.perform(post("/chair/" + id + "/accept").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chair"))
                .andExpect(flash().attribute("successMessage", "Submission accepted."));

        assertThat(submissionRepository.findById(id).orElseThrow().getStatus())
                .isEqualTo(SubmissionStatus.ACCEPTED);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", id);
        assertThat(audits).anyMatch(e -> "eve.chair".equals(e.getActor())
                && "SUBMISSION_ACCEPTED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("eve.chair")
    void rejectHappyPathFlipsStatusAndWritesAudit() throws Exception {
        Submission staged = stageRow(1L, SubmissionStatus.UNDER_REVIEW);
        Long id = staged.getId();

        mockMvc.perform(post("/chair/" + id + "/reject").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/chair"))
                .andExpect(flash().attribute("successMessage", "Submission rejected."));

        assertThat(submissionRepository.findById(id).orElseThrow().getStatus())
                .isEqualTo(SubmissionStatus.REJECTED);

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", id);
        assertThat(audits).anyMatch(e -> "eve.chair".equals(e.getActor())
                && "SUBMISSION_REJECTED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("eve.chair")
    void promoteForbiddenWhenStatusNotSubmitted() throws Exception {
        Submission staged = stageRow(1L, SubmissionStatus.UNDER_REVIEW);
        Long id = staged.getId();

        mockMvc.perform(post("/chair/" + id + "/promote").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(submissionRepository.findById(id).orElseThrow().getStatus())
                .isEqualTo(SubmissionStatus.UNDER_REVIEW);
    }

    @Test
    @WithUserDetails("eve.chair")
    void acceptForbiddenWhenStatusNotUnderReview() throws Exception {
        Submission staged = stageRow(1L, SubmissionStatus.SUBMITTED);
        Long id = staged.getId();

        mockMvc.perform(post("/chair/" + id + "/accept").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(submissionRepository.findById(id).orElseThrow().getStatus())
                .isEqualTo(SubmissionStatus.SUBMITTED);
    }

    @Test
    @WithUserDetails("carol.reviewer")
    void nonChairCannotInvokeChairActions() throws Exception {
        Submission staged = stageRow(1L, SubmissionStatus.UNDER_REVIEW);
        Long id = staged.getId();

        mockMvc.perform(post("/chair/" + id + "/accept").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(submissionRepository.findById(id).orElseThrow().getStatus())
                .isEqualTo(SubmissionStatus.UNDER_REVIEW);
    }
}
