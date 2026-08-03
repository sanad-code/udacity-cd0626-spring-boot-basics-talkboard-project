package com.devsummit.talkboard.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties("audit")
@Validated
public class AuditProperties {

    @NotNull
    private final String defaultActor;

    @Size(min = 1, max = 64)
    private final String correlationHeader;

    public AuditProperties(String defaultActor, String correlationHeader) {
        this.defaultActor = defaultActor;
        this.correlationHeader = correlationHeader;
    }

    public String getDefaultActor() { return defaultActor; }
    public String getCorrelationHeader() { return correlationHeader; }
}
