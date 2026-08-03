package com.devsummit.talkboard.scoring;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RubricService {

    public Map<String, Double> currentWeights() {
        return Map.of(
                "novelty", 0.4,
                "clarity", 0.3,
                "relevance", 0.3
        );
    }
}
