package com.devsummit.talkboard.integration.review;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class ReviewerQueueTests {

    @Autowired MockMvc mockMvc;

    @Test
    @WithUserDetails("fran.dual")
    void selfAuthoredSubmissionsAreFilteredFromQueue() throws Exception {
        MvcResult result = mockMvc.perform(get("/reviews/queue"))
                .andExpect(status().isOk())
                .andExpect(view().name("reviewer/queue"))
                .andReturn();

        String body = result.getResponse().getContentAsString();

        assertThat(body).contains("Spring Boot 4 in Practice");
        assertThat(body).contains("Reactive Patterns with Project Reactor");
        assertThat(body).contains("AOP Without Tears");

        assertThat(body).doesNotContain("A Tour of SpEL");
        assertThat(body).doesNotContain("/reviews/score/5");
    }
}
