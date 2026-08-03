package com.devsummit.talkboard.step8;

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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Step8AuditAspectTests {

    @Autowired MockMvc mockMvc;
    @Autowired AuditEntryRepository auditEntryRepository;
    @Autowired SubmissionRepository submissionRepository;

    @Test
    @WithUserDetails("dan.reviewer")
    void successfulReviewWritesAuditEntryWithActorName() throws Exception {
        long before = auditEntryRepository.findByTargetTypeAndTargetId("Submission", 3L).size();

        mockMvc.perform(post("/reviews/score/3")
                        .with(csrf())
                        .param("noveltyScore", "4")
                        .param("clarityScore", "5")
                        .param("relevanceScore", "5"))
                .andExpect(status().is3xxRedirection());

        List<AuditEntry> after = auditEntryRepository.findByTargetTypeAndTargetId("Submission", 3L);
        assertThat(after).hasSize((int) before + 1);

        assertThat(after).anyMatch(e -> "dan.reviewer".equals(e.getActor())
                && "REVIEW_SUBMITTED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("alice.speaker")
    void directSubmissionWritesAuditEntryWithActorName() throws Exception {
        mockMvc.perform(post("/submissions")
                        .with(csrf())
                        .param("title", "Audit trail integration talk")
                        .param("abstractText", "Direct-submit path emits a SUBMISSION_SUBMITTED row.")
                        .param("talkType", "TALK"))
                .andExpect(status().is3xxRedirection());

        Submission justSubmitted = submissionRepository.findBySpeakerIdOrderBySubmittedAtDesc(1L).get(0);

        List<AuditEntry> auditRows = auditEntryRepository.findByTargetTypeAndTargetId(
                "Submission", justSubmitted.getId());

        assertThat(auditRows).anyMatch(e -> "alice.speaker".equals(e.getActor())
                && "SUBMISSION_SUBMITTED".equals(e.getAction()));
    }
}
