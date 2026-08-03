package com.devsummit.talkboard.ops;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
public class SchedulingHealthIndicator implements HealthIndicator {

    private final SchedulingClient client;

    public SchedulingHealthIndicator(SchedulingClient client) {
        this.client = client;
    }

    // LEARNER_TODO (Step 7.3): Implement this health check by querying the scheduling client.
    //                          The Health.up() / Health.down() factory methods produce the result;
    //                          .withDetail(key, value) attaches diagnostic info.
    @Override
    public Health health() {
        if (client.isReachable()) {
            return Health.up().build();
        }
        return Health.down().withDetail("reason", "Scheduling subsystem is unreachable.").build();
    }
}
