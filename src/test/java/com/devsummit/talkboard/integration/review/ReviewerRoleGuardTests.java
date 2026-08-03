package com.devsummit.talkboard.integration.review;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ReviewerRoleGuardTests {

    @Autowired MockMvc mockMvc;

    @Test
    @WithUserDetails("alice.speaker")
    void speakerCannotViewReviewerQueue() throws Exception {
        mockMvc.perform(get("/reviews/queue"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails("alice.speaker")
    void speakerCannotViewScoringForm() throws Exception {
        mockMvc.perform(get("/reviews/score/1"))
                .andExpect(status().isForbidden());
    }
}
