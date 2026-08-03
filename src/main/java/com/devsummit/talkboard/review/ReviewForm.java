package com.devsummit.talkboard.review;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ReviewForm {

    @NotNull
    @Min(1) @Max(5)
    private Integer noveltyScore;

    // LEARNER_TODO (Step 5.1): Require this score to be present and within the inclusive range 1 to 5.
    //                          See noveltyScore above for the constraint pattern.
    @NotNull
    @Min(1) @Max(5)
    private Integer clarityScore;

    // LEARNER_TODO (Step 5.2): Apply the same constraints as clarityScore (and noveltyScore above).
    @NotNull
    @Min(1) @Max(5)
    private Integer relevanceScore;

    // LEARNER_TODO (Step 5.3): Cap this optional field at 500 characters.
    @Size(max = 500)
    private String comment;

    public Integer getNoveltyScore() { return noveltyScore; }
    public void setNoveltyScore(Integer noveltyScore) { this.noveltyScore = noveltyScore; }
    public Integer getClarityScore() { return clarityScore; }
    public void setClarityScore(Integer clarityScore) { this.clarityScore = clarityScore; }
    public Integer getRelevanceScore() { return relevanceScore; }
    public void setRelevanceScore(Integer relevanceScore) { this.relevanceScore = relevanceScore; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
