CREATE TABLE sport_activity (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    sport_name       VARCHAR(60)  NOT NULL,
    duration_minutes INTEGER      NOT NULL,
    activity_date    DATE         NOT NULL,
    notes            VARCHAR(255)
);

CREATE INDEX idx_sport_activity_date ON sport_activity (activity_date);
