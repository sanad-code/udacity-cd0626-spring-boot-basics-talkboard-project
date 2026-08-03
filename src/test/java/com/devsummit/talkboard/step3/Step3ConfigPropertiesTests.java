package com.devsummit.talkboard.step3;

import com.devsummit.talkboard.config.ConferenceProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class Step3ConfigPropertiesTests {

    @Autowired ConferenceProperties conferenceProperties;

    @Test
    void programNameBound() {
        assertThat(conferenceProperties.getProgramName()).isEqualTo("DevSummit 2027");
    }

    @Test
    void weightsBound() {
        assertThat(conferenceProperties.getNoveltyWeight()).isEqualTo(4.0);
        assertThat(conferenceProperties.getClarityWeight()).isEqualTo(3.0);
        assertThat(conferenceProperties.getRelevanceWeight()).isEqualTo(3.0);
    }

    @Test
    void deadlineIsInTheFuture() {
        assertThat(conferenceProperties.getSubmissionDeadline())
                .isAfter(java.time.LocalDate.now());
    }
}
