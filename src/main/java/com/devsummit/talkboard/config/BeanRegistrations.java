package com.devsummit.talkboard.config;

import com.devsummit.talkboard.audit.AuditContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.web.context.WebApplicationContext;

@Configuration
public class BeanRegistrations {

    @Bean
    @Scope(value = WebApplicationContext.SCOPE_SESSION, proxyMode = ScopedProxyMode.TARGET_CLASS)
    public SessionGreeting sessionGreeting() {
        return new SessionGreeting();
    }

    // LEARNER_TODO (Step 2.2): Give this bean request scope with a target-class proxy.
    //                          See sessionGreeting() above for the scope-with-proxy annotation shape.
    @Bean
    @Scope(value = WebApplicationContext.SCOPE_REQUEST, proxyMode = ScopedProxyMode.TARGET_CLASS)
    public AuditContext auditContext() {
        return new AuditContext();
    }

    public static class SessionGreeting {
        public String greet(String name) {
            return "Hello, " + name + "!";
        }
    }
}
