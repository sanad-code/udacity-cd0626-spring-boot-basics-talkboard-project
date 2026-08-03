package com.devsummit.talkboard.ops;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class SchedulingClient {

    private final AtomicInteger callCounter = new AtomicInteger(0);

    public boolean isReachable() {
        return callCounter.incrementAndGet() % 5 != 0;
    }
}
