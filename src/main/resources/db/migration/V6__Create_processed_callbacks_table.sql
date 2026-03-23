CREATE TABLE processed_callbacks (
    tracking_id VARCHAR(100) PRIMARY KEY,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX idx_processed_callbacks_tracking_id ON processed_callbacks(tracking_id);

