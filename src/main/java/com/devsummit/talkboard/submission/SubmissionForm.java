package com.devsummit.talkboard.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SubmissionForm {

    @NotBlank
    @Size(max = 120)
    private String title;

    // LEARNER_TODO (Step 4.1): Make this field required (non-blank) and cap its length at 1500 characters.
    //                          See title above for the constraint pattern.
    @NotBlank
    @Size(max = 1500)
    private String abstractText;

    // LEARNER_TODO (Step 4.2): Validate this enum field so the form rejects unselected options.
    @NotNull
    private TalkType talkType;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAbstractText() { return abstractText; }
    public void setAbstractText(String abstractText) { this.abstractText = abstractText; }

    public TalkType getTalkType() { return talkType; }
    public void setTalkType(TalkType talkType) { this.talkType = talkType; }
}
