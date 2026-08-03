package com.devsummit.talkboard.scoring;

import com.devsummit.talkboard.review.Review;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ScoreAggregator {

    public double aggregate(List<Review> reviews, Map<String, Double> weights) {
        if (reviews == null || reviews.isEmpty()) {
            return 0.0;
        }
        double total = 0.0;
        for (Review r : reviews) {
            total += r.getNoveltyScore() * weights.getOrDefault("novelty", 0.0)
                    + r.getClarityScore() * weights.getOrDefault("clarity", 0.0)
                    + r.getRelevanceScore() * weights.getOrDefault("relevance", 0.0);
        }
        return total / reviews.size();
    }
}
