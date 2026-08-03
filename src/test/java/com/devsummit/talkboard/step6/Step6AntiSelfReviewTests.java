package com.devsummit.talkboard.step6;

import com.devsummit.talkboard.review.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Step6AntiSelfReviewTests {

    @Autowired MockMvc mockMvc;
    @Autowired ReviewRepository reviewRepository;

    @Test
    @WithUserDetails("fran.dual")
    void speakerCannotReviewOwnSubmission() throws Exception {
        mockMvc.perform(post("/reviews/score/5")
                        .with(csrf())
                        .param("noveltyScore", "5")
                        .param("clarityScore", "5")
                        .param("relevanceScore", "5"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("carol.reviewer")
    void otherReviewerCanReviewSubmission() throws Exception {
        assertThat(reviewRepository.existsBySubmissionIdAndReviewerId(5L, 3L)).isFalse();

        mockMvc.perform(post("/reviews/score/5")
                        .with(csrf())
                        .param("noveltyScore", "4")
                        .param("clarityScore", "4")
                        .param("relevanceScore", "4"))
                .andExpect(status().is3xxRedirection());

        assertThat(reviewRepository.existsBySubmissionIdAndReviewerId(5L, 3L)).isTrue();
    }
}
