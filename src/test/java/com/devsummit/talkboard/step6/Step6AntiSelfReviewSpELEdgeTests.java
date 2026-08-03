package com.devsummit.talkboard.step6;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class Step6AntiSelfReviewSpELEdgeTests {

    @Autowired MockMvc mockMvc;

    @Test
    @WithUserDetails("carol.reviewer")
    void missingSubmissionReturns404() throws Exception {
        mockMvc.perform(post("/reviews/score/9999")
                        .with(csrf())
                        .param("noveltyScore", "5")
                        .param("clarityScore", "5")
                        .param("relevanceScore", "5"))
                .andExpect(status().isNotFound());
    }
}
