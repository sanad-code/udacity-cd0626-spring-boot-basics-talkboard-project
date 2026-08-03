package com.devsummit.talkboard.step4;

import com.devsummit.talkboard.submission.SubmissionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class Step4SpeakerSubmissionTests {

    @Autowired MockMvc mockMvc;
    @Autowired SubmissionRepository submissionRepository;

    @Test
    @WithUserDetails("alice.speaker")
    void validSubmissionPersistsAndRedirects() throws Exception {
        long before = submissionRepository.count();

        mockMvc.perform(post("/submissions")
                        .with(csrf())
                        .param("title", "A great talk")
                        .param("abstractText", "An abstract longer than blank.")
                        .param("talkType", "TALK"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/submissions/mine"));

        assertThat(submissionRepository.count()).isEqualTo(before + 1);
    }

    @Test
    @WithUserDetails("alice.speaker")
    void invalidSubmissionStaysOnFormWithErrors() throws Exception {
        long before = submissionRepository.count();

        mockMvc.perform(post("/submissions")
                        .with(csrf())
                        .param("title", "")
                        .param("abstractText", "")
                        .param("talkType", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("submissions/new"))
                .andExpect(model().attributeHasFieldErrors("submissionForm", "title", "abstractText", "talkType"));

        assertThat(submissionRepository.count()).isEqualTo(before);
    }
}
