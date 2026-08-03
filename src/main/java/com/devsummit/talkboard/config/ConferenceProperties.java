package com.devsummit.talkboard.config;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;

// LEARNER_TODO (Step 3.1): Bind this class to the "conference" property block in application.yml
//                          and enable Jakarta Bean Validation on its fields.
//                          See AuditProperties for the class-level annotation pair.
@ConfigurationProperties("conference")
@Validated
public class ConferenceProperties {

    // LEARNER_TODO (Step 3.2): Require this field to be non-null.
    //                          See AuditProperties.defaultActor for the constraint pattern.
    @NotNull
    private final String programName;

    // LEARNER_TODO (Step 3.3): Require this date to be in the future.
    @Future
    private final LocalDate submissionDeadline;

    @Min(0) @Max(10)
    private final double noveltyWeight;

    // LEARNER_TODO (Step 3.4): Constrain this weight to the 0-10 range.
    //                          See noveltyWeight above for the pattern.
    @Min(0) @Max(10)
    private final double clarityWeight;

    // LEARNER_TODO (Step 3.5): Constrain this weight to the 0-10 range.
    //                          See noveltyWeight above for the pattern.
    @Min(0) @Max(10)
    private final double relevanceWeight;

    public ConferenceProperties(String programName, LocalDate submissionDeadline,
                                double noveltyWeight, double clarityWeight, double relevanceWeight) {
        this.programName = programName;
        this.submissionDeadline = submissionDeadline;
        this.noveltyWeight = noveltyWeight;
        this.clarityWeight = clarityWeight;
        this.relevanceWeight = relevanceWeight;
    }

    public String getProgramName() { return programName; }
    public LocalDate getSubmissionDeadline() { return submissionDeadline; }
    public double getNoveltyWeight() { return noveltyWeight; }
    public double getClarityWeight() { return clarityWeight; }
    public double getRelevanceWeight() { return relevanceWeight; }
}
