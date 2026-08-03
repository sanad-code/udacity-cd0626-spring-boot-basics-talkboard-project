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
class MyReviewsTests {

    @Autowired MockMvc mockMvc;

    @Test
    @WithUserDetails("alice.speaker")
    void nonReviewerForbidden() throws Exception {
        mockMvc.perform(get("/reviews/mine"))
                .andExpect(status().isForbidden());
    }
}
