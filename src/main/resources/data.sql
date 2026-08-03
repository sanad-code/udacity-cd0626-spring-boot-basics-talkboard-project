INSERT INTO users (id, username, display_name, password) VALUES
  (1, 'alice.speaker', 'Alice (Speaker)', '$2y$10$S2wwlppmWbgE2.bEpE1ZMuEfj1uEHfkrDI4ZtOxt.Tj92AfTVsAkS'),
  (2, 'bob.speaker', 'Bob (Speaker)', '$2y$10$S2wwlppmWbgE2.bEpE1ZMuEfj1uEHfkrDI4ZtOxt.Tj92AfTVsAkS'),
  (3, 'carol.reviewer', 'Carol (Reviewer)', '$2y$10$S2wwlppmWbgE2.bEpE1ZMuEfj1uEHfkrDI4ZtOxt.Tj92AfTVsAkS'),
  (4, 'dan.reviewer', 'Dan (Reviewer)', '$2y$10$S2wwlppmWbgE2.bEpE1ZMuEfj1uEHfkrDI4ZtOxt.Tj92AfTVsAkS'),
  (5, 'eve.chair', 'Eve (Chair)', '$2y$10$S2wwlppmWbgE2.bEpE1ZMuEfj1uEHfkrDI4ZtOxt.Tj92AfTVsAkS'),
  (6, 'fran.dual', 'Fran (Speaker + Reviewer)', '$2y$10$S2wwlppmWbgE2.bEpE1ZMuEfj1uEHfkrDI4ZtOxt.Tj92AfTVsAkS');

INSERT INTO user_roles (user_id, role) VALUES
  (1, 'SPEAKER'),
  (2, 'SPEAKER'),
  (3, 'REVIEWER'),
  (4, 'REVIEWER'),
  (5, 'CHAIR'),
  (6, 'SPEAKER'),
  (6, 'REVIEWER');

INSERT INTO submissions (id, speaker_id, title, abstract_text, talk_type, status, submitted_at, last_edited_at) VALUES
  (1, 1, 'Spring Boot 4 in Practice', 'Alice presents how to structure Boot 4 apps. In this talk we cover modular starters and configuration property binding.', 'TALK', 'UNDER_REVIEW', DATEADD('DAY', -25, CURRENT_TIMESTAMP), DATEADD('DAY', -25, CURRENT_TIMESTAMP)),
  (2, 1, 'Reactive Patterns with Project Reactor', 'A workshop on reactive composition. Alice walks attendees through Flux and Mono.', 'WORKSHOP', 'UNDER_REVIEW', DATEADD('DAY', -22, CURRENT_TIMESTAMP), DATEADD('DAY', -22, CURRENT_TIMESTAMP)),
  (3, 2, 'AOP Without Tears', 'Bob covers when AOP is worth it and when it is overkill. My approach favours interceptors over heavy aspects.', 'TALK', 'UNDER_REVIEW', DATEADD('DAY', -18, CURRENT_TIMESTAMP), DATEADD('DAY', -18, CURRENT_TIMESTAMP)),
  (4, 2, 'Validation Deep Dive', 'Bob explains Jakarta Bean Validation 3.1. I dig into composed constraints and groups.', 'TALK', 'SUBMITTED', DATEADD('DAY', -12, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP)),
  (5, 6, 'A Tour of SpEL', 'Fran walks through Spring Expression Language end to end. I show practical method-security examples.', 'TALK', 'UNDER_REVIEW', DATEADD('DAY', -8, CURRENT_TIMESTAMP), DATEADD('DAY', -8, CURRENT_TIMESTAMP)),
  (6, 6, 'Thymeleaf Layouts That Scale', 'Fran demonstrates fragment composition. My layouts work at any team size.', 'WORKSHOP', 'DRAFT', DATEADD('DAY', -5, CURRENT_TIMESTAMP), DATEADD('DAY', -5, CURRENT_TIMESTAMP)),
  (7, 2, 'Tales from the Trenches', 'Bob shares post-mortems from production outages he ran across three years on call. I withdrew this talk to revise it before resubmitting.', 'TALK', 'WITHDRAWN', DATEADD('DAY', -3, CURRENT_TIMESTAMP), DATEADD('DAY', -3, CURRENT_TIMESTAMP));

INSERT INTO reviews (id, submission_id, reviewer_id, novelty_score, clarity_score, relevance_score, comment, submitted_at) VALUES
  (1, 1, 3, 4, 5, 5, 'Well-scoped talk. Recommend accepting.', CURRENT_TIMESTAMP),
  (2, 1, 4, 4, 4, 5, 'Solid topic and abstract.', CURRENT_TIMESTAMP),
  (3, 3, 3, 3, 4, 4, 'Good practical framing.', CURRENT_TIMESTAMP);

ALTER TABLE users        ALTER COLUMN id RESTART WITH 100;
ALTER TABLE submissions  ALTER COLUMN id RESTART WITH 100;
ALTER TABLE reviews      ALTER COLUMN id RESTART WITH 100;
