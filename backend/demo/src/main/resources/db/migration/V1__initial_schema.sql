CREATE TABLE IF NOT EXISTS demo_logs (
    id SERIAL PRIMARY KEY,
    message TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO demo_logs (message) VALUES ('System initialized');
