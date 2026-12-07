CREATE TABLE water_intake (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    amount_ml   INTEGER   NOT NULL,
    consumed_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_water_intake_consumed_at ON water_intake (consumed_at);

-- Single-row table: the daily goal of the (currently single) user.
CREATE TABLE hydration_goal (
    id            BIGINT PRIMARY KEY,
    daily_goal_ml INTEGER NOT NULL
);

INSERT INTO hydration_goal (id, daily_goal_ml) VALUES (1, 2000);
