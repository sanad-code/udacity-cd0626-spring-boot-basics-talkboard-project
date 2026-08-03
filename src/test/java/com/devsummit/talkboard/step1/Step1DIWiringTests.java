package com.devsummit.talkboard.step1;

import com.devsummit.talkboard.review.Review;
import com.devsummit.talkboard.scoring.RubricService;
import com.devsummit.talkboard.scoring.ScoreAggregator;
import com.devsummit.talkboard.scoring.ScoringEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class Step1DIWiringTests {

    @Autowired ScoringEngine scoringEngine;
    @Autowired RubricService rubricService;
    @Autowired ScoreAggregator scoreAggregator;

    @Test
    void scoringEngineBeanExists() {
        assertThat(scoringEngine).isNotNull();
    }

    @Test
    void collaboratorsAreInjected() {
        Review r = new Review(1L, 1L, 5, 5, 5, null);
        double score = scoringEngine.scoreSubmission(List.of(r));
        assertThat(score).isGreaterThan(0.0);
    }
}
