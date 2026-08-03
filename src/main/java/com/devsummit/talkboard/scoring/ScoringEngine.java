package com.devsummit.talkboard.scoring;

import com.devsummit.talkboard.review.Review;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ScoringEngine {

    // LEARNER_TODO (Step 1.1): Add fields for this service's collaborators.
    //                          See AuthorLookupService for an example of constructor injection.
    private final RubricService rubricService;
    private final ScoreAggregator scoreAggregator;
    private Map<String, Double> cachedWeights;

    // LEARNER_TODO (Step 1.2): Replace this constructor so the collaborators are wired in.
    public ScoringEngine(RubricService rubricService, ScoreAggregator scoreAggregator) {
        this.rubricService = rubricService;
        this.scoreAggregator = scoreAggregator;
    }

    // LEARNER_TODO (Step 2.1): Pre-load the rubric weights into cachedWeights once after construction.
    //                          See ScoringWarmupCache for the post-construct lifecycle pattern.
    @PostConstruct
    void warmUp() {
        this.cachedWeights = rubricService.currentWeights();
    }

    public double scoreSubmission(List<Review> reviews) {
        Map<String, Double> weights = cachedWeights != null ? cachedWeights : rubricService.currentWeights();
        // LEARNER_TODO (Step 1.3): Use your collaborators to compute the weighted score for these reviews.
        return scoreAggregator.aggregate(reviews, weights);
    }
}
