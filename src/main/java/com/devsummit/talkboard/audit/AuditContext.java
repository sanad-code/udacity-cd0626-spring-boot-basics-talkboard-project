package com.devsummit.talkboard.audit;

import java.util.UUID;

public class AuditContext {

    private String actorUsername;
    private String correlationId = UUID.randomUUID().toString();

    public String getActorUsername() { return actorUsername; }
    public void setActorUsername(String actorUsername) { this.actorUsername = actorUsername; }

    public String getCorrelationId() { return correlationId; }
    public void setCorrelationId(String correlationId) { this.correlationId = correlationId; }
}
