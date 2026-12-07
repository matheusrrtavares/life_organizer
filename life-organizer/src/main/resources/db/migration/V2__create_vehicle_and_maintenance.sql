CREATE TABLE vehicle (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    nickname           VARCHAR(60)  NOT NULL,
    model              VARCHAR(100) NOT NULL,
    license_plate      VARCHAR(10),
    current_mileage_km INTEGER      NOT NULL
);

CREATE TABLE maintenance_record (
    id                      BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id              BIGINT         NOT NULL,
    type                    VARCHAR(30)    NOT NULL,
    service_date            DATE           NOT NULL,
    mileage_km              INTEGER        NOT NULL,
    cost                    DECIMAL(15, 2),
    notes                   VARCHAR(255),
    next_service_mileage_km INTEGER,
    next_service_date       DATE,
    CONSTRAINT fk_maintenance_record_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle (id) ON DELETE CASCADE
);

CREATE INDEX idx_maintenance_record_vehicle ON maintenance_record (vehicle_id);
