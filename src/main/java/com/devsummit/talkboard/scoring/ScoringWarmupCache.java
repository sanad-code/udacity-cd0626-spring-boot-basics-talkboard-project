package com.devsummit.talkboard.scoring;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ScoringWarmupCache {

    private final RubricService rubricService;
    private final Map<String, Double> cache = new ConcurrentHashMap<>();

    public ScoringWarmupCache(RubricService rubricService) {
        this.rubricService = rubricService;
    }

    @PostConstruct
    void prime() {
        cache.putAll(rubricService.currentWeights());
    }

    public Map<String, Double> getCachedWeights() {
        return Map.copyOf(cache);
    }
}
