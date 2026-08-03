package com.devsummit.talkboard.integration.review;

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
class ReviewStatusGateTests {

    @Autowired MockMvc mockMvc;
    @Autowired ReviewRepository reviewRepository;

    @Test
    @WithUserDetails("carol.reviewer")
    void cannotReviewDraftSubmission() throws Exception {
        long before = reviewRepository.count();

        mockMvc.perform(post("/reviews/score/6")
                        .with(csrf())
                        .param("noveltyScore", "4")
                        .param("clarityScore", "4")
                        .param("relevanceScore", "4"))
                .andExpect(status().isForbidden());

        assertThat(reviewRepository.count()).isEqualTo(before);
    }

    @Test
    @WithUserDetails("carol.reviewer")
    void cannotReviewWithdrawnSubmission() throws Exception {
        long before = reviewRepository.count();

        mockMvc.perform(post("/reviews/score/7")
                        .with(csrf())
                        .param("noveltyScore", "4")
                        .param("clarityScore", "4")
                        .param("relevanceScore", "4"))
                .andExpect(status().isForbidden());

        assertThat(reviewRepository.count()).isEqualTo(before);
    }
}
