# TalkBoard

A conference talk submission and review system, built on Spring Boot 4 / Spring
Framework 7 / JDK 25. Speakers submit, save as draft, edit, withdraw, resubmit,
and delete talks. Reviewers score talks against a three-dimensional rubric.
A Chair promotes Submissions into review and decides Accept or Reject.

## Stack

Spring Boot 4.0.6, Spring Framework 7, JDK 25 LTS, Jakarta EE 11, Hibernate
(via spring-boot-starter-data-jpa), H2 in-memory database, Thymeleaf, Spring
Security, Spring AOP (via spring-boot-starter-aspectj).

## Run

    ./mvnw spring-boot:run

Open http://localhost:8080. Six seed users are created on each restart from
`src/main/resources/data.sql`:

| Username | Role(s) | Password |
|---|---|---|
| `alice.speaker` | SPEAKER | `password123` |
| `bob.speaker` | SPEAKER | `password123` |
| `carol.reviewer` | REVIEWER | `password123` |
| `dan.reviewer` | REVIEWER | `password123` |
| `eve.chair` | CHAIR | `password123` |
| `fran.dual` | SPEAKER + REVIEWER | `password123` |

## Test

    ./mvnw test

49 tests cover lifecycle transitions, SpEL authorization predicates, the
anti-self-review gate, the audit aspect, and the scoring engine.

## Diagrams

- [Architecture](diagrams/talkboard-architecture.svg): layered view + cross-cutting concerns
- [Domain model](diagrams/talkboard-class-diagram.svg): entities, relationships, enums
- [Reviewer flow](diagrams/talkboard-sequence-review-flow.svg): SpEL anti-self-review gate + audit aspect

## Submission lifecycle

Submissions move through six states. Speakers own the transitions in/out of
DRAFT and WITHDRAWN. The Chair owns the transitions out of SUBMITTED and
UNDER_REVIEW. Reviewers only act when status is SUBMITTED or UNDER_REVIEW.

| State | Set by | Speaker can edit | Speaker can withdraw | Speaker can delete | Reviewable |
|---|---|---|---|---|---|
| DRAFT | Speaker (Save as draft) | yes | no | yes | no |
| SUBMITTED | Speaker (Submit) | no | yes | no | yes |
| UNDER_REVIEW | Chair (Promote) | no | yes | no | yes |
| WITHDRAWN | Speaker (Withdraw) | yes | no | yes | no |
| ACCEPTED | Chair (Accept) | no | no | no | no (final) |
| REJECTED | Chair (Reject) | no | no | no | no (final) |

Resubmitting a WITHDRAWN talk clears any prior Reviews. Content changed while
withdrawn means earlier scores are stale and must not carry over. Deleting a
DRAFT or WITHDRAWN talk cascade-removes any attached Reviews.
