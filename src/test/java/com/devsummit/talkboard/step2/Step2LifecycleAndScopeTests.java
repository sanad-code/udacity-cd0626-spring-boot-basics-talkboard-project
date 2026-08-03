package com.devsummit.talkboard.step2;

import com.devsummit.talkboard.audit.AuditContext;
import com.devsummit.talkboard.scoring.ScoringEngine;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class Step2LifecycleAndScopeTests {

    @Autowired ScoringEngine scoringEngine;
    @Autowired AuditContext auditContext;

    @Test
    void postConstructRanAndCachedWeights() throws Exception {
        Field f = ScoringEngine.class.getDeclaredField("cachedWeights");
        f.setAccessible(true);
        Object cached = f.get(scoringEngine);
        assertThat(cached).isNotNull();
    }

    @Test
    void auditContextIsAScopedProxy() {
        assertThat(auditContext.getClass().getName()).contains("$$");
    }
}
