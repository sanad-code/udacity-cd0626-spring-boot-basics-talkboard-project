package com.devsummit.talkboard.integration.submission;

import com.devsummit.talkboard.submission.Submission;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MySubmissionsTests {

    @Autowired MockMvc mockMvc;

    @Test
    @WithUserDetails("alice.speaker")
    void submitPostRedirectsToMineWithFlash() throws Exception {
        mockMvc.perform(post("/submissions")
                        .with(csrf())
                        .param("title", "Method Security in Practice")
                        .param("abstractText", "A tour of @PreAuthorize and SpEL for ownership checks.")
                        .param("talkType", "TALK"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"))
                .andExpect(flash().attribute("successMessage", "Submission accepted."));
    }

    @Test
    @WithUserDetails("carol.reviewer")
    void nonSpeakerForbidden() throws Exception {
        mockMvc.perform(get("/submissions/mine"))
                .andExpect(status().isForbidden());
    }
}
