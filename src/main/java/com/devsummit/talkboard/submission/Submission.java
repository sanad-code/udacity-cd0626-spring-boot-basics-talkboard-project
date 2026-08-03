package com.devsummit.talkboard.submission;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long speakerId;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 1500)
    private String abstractText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private TalkType talkType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private SubmissionStatus status;

    @Column(nullable = false)
    private Instant submittedAt;

    @Column(nullable = false)
    private Instant lastEditedAt;

    protected Submission() { }

    public Submission(Long speakerId, String title, String abstractText, TalkType talkType, SubmissionStatus status) {
        this.speakerId = speakerId;
        this.title = title;
        this.abstractText = abstractText;
        this.talkType = talkType;
        this.status = status;
        this.submittedAt = Instant.now();
        this.lastEditedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getSpeakerId() { return speakerId; }
    public String getTitle() { return title; }
    public String getAbstractText() { return abstractText; }
    public TalkType getTalkType() { return talkType; }
    public SubmissionStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public Instant getLastEditedAt() { return lastEditedAt; }

    public void setStatus(SubmissionStatus status) { this.status = status; }
    public void touchLastEdited() { this.lastEditedAt = Instant.now(); }

    public void editContent(String title, String abstractText, TalkType talkType) {
        this.title = title;
        this.abstractText = abstractText;
        this.talkType = talkType;
        this.lastEditedAt = Instant.now();
    }

    public String getAnonymisedAbstract() {
        String text = abstractText == null ? "" : abstractText;
        text = text.replaceAll("(?i)\\b(I|me|my|mine|myself)\\b", "[anon]");
        return text;
    }
}
