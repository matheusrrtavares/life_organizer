CREATE TABLE financial_transaction (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    type             VARCHAR(20)    NOT NULL,
    category         VARCHAR(30)    NOT NULL,
    amount           DECIMAL(15, 2) NOT NULL,
    transaction_date DATE           NOT NULL,
    description      VARCHAR(255)
);

CREATE INDEX idx_financial_transaction_date ON financial_transaction (transaction_date);
