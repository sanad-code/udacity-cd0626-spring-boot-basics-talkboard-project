package com.devsummit.talkboard.step5;

import com.devsummit.talkboard.review.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class Step5ReviewerQueueAndScoringTests {

    @Autowired MockMvc mockMvc;
    @Autowired ReviewRepository reviewRepository;

    @Test
    @WithUserDetails("carol.reviewer")
    void queueShowsAnonymisedAbstracts() throws Exception {
        mockMvc.perform(get("/reviews/queue"))
                .andExpect(status().isOk())
                .andExpect(view().name("reviewer/queue"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("[anon]")));
    }

    @Test
    @WithUserDetails("dan.reviewer")
    void validScorePersistsAndRedirects() throws Exception {
        long before = reviewRepository.count();
        mockMvc.perform(post("/reviews/score/2")
                        .with(csrf())
                        .param("noveltyScore", "4")
                        .param("clarityScore", "5")
                        .param("relevanceScore", "5")
                        .param("comment", "Good talk."))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/reviews/mine"));

        assertThat(reviewRepository.count()).isEqualTo(before + 1);
    }

    @Test
    @WithUserDetails("carol.reviewer")
    void invalidScoreReturnsFormWithErrors() throws Exception {
        long before = reviewRepository.count();
        mockMvc.perform(post("/reviews/score/2")
                        .with(csrf())
                        .param("noveltyScore", "9")
                        .param("clarityScore", "")
                        .param("relevanceScore", "")
                        .param("comment", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("reviewer/scoring-form"));

        assertThat(reviewRepository.count()).isEqualTo(before);
    }
}
