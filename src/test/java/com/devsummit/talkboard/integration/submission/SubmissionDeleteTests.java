package com.devsummit.talkboard.integration.submission;

import com.devsummit.talkboard.audit.AuditEntry;
import com.devsummit.talkboard.audit.AuditEntryRepository;
import com.devsummit.talkboard.review.Review;
import com.devsummit.talkboard.review.ReviewRepository;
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
class SubmissionDeleteTests {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissionRepository;
    @Autowired ReviewRepository reviewRepository;
    @Autowired AuditEntryRepository auditEntryRepository;

    private Submission stageRow(Long speakerId, SubmissionStatus status) {
        Submission s = new Submission(speakerId, "Stage title", "Stage abstract for delete test.", TalkType.TALK, status);
        return submissionRepository.save(s);
    }

    @Test
    @WithUserDetails("bob.speaker")
    void deleteHappyPathRemovesRowAndWritesAudit() throws Exception {
        Submission staged = stageRow(2L, SubmissionStatus.DRAFT);
        Long id = staged.getId();
        long auditCountBefore = auditEntryRepository.findByTargetTypeAndTargetId("Submission", id).size();

        mockMvc.perform(post("/submissions/" + id + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Submission deleted."));

        assertThat(submissionRepository.findById(id)).isEmpty();

        List<AuditEntry> audits = auditEntryRepository.findByTargetTypeAndTargetId("Submission", id);
        assertThat(audits).hasSize((int) auditCountBefore + 1);
        assertThat(audits).anyMatch(e -> "bob.speaker".equals(e.getActor())
                && "SUBMISSION_DELETED".equals(e.getAction()));
    }

    @Test
    @WithUserDetails("alice.speaker")
    void deleteForbiddenWhenNotOwner() throws Exception {
        Submission staged = stageRow(2L, SubmissionStatus.WITHDRAWN);
        Long id = staged.getId();

        mockMvc.perform(post("/submissions/" + id + "/delete").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(submissionRepository.findById(id)).isPresent();
    }

    @Test
    @WithUserDetails("bob.speaker")
    void deleteForbiddenWhenStatusSubmitted() throws Exception {
        Submission staged = stageRow(2L, SubmissionStatus.SUBMITTED);
        Long id = staged.getId();

        mockMvc.perform(post("/submissions/" + id + "/delete").with(csrf()))
                .andExpect(status().isForbidden());

        assertThat(submissionRepository.findById(id)).isPresent();
    }

    @Test
    @WithUserDetails("bob.speaker")
    void deleteCascadesAttachedReviews() throws Exception {
        Submission staged = stageRow(2L, SubmissionStatus.WITHDRAWN);
        Long id = staged.getId();

        reviewRepository.save(new Review(id, 3L, 4, 4, 4, "Stale review that must not survive delete."));
        assertThat(reviewRepository.findBySubmissionId(id)).isNotEmpty();

        mockMvc.perform(post("/submissions/" + id + "/delete").with(csrf()))
                .andExpect(status().is3xxRedirection());

        assertThat(submissionRepository.findById(id)).isEmpty();
        assertThat(reviewRepository.findBySubmissionId(id)).isEmpty();
    }
}
