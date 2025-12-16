
CREATE TABLE orders (
    id VARCHAR(64) PRIMARY KEY,
    poster_id VARCHAR(64) NOT NULL,
    poster_type VARCHAR(50) NOT NULL,
    poster_name VARCHAR(255),
    order_type VARCHAR(50) NOT NULL,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    grade_level VARCHAR(100),
    location VARCHAR(255),
    schedule VARCHAR(255),
    hourly_rate DECIMAL(10, 2),
    contact_info VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE order_subjects (
    order_id VARCHAR(64) NOT NULL,
    subject VARCHAR(255),
    CONSTRAINT fk_order_subjects_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE TABLE applications (
    id VARCHAR(64) PRIMARY KEY,
    order_id VARCHAR(64) NOT NULL,
    applicant_id VARCHAR(64) NOT NULL,
    applicant_type VARCHAR(50) NOT NULL,
    applicant_name VARCHAR(255),
    message VARCHAR(1000) NOT NULL,
    status VARCHAR(50) NOT NULL,
    rejection_reason VARCHAR(500),
    applied_at TIMESTAMP NOT NULL,
    reviewed_at TIMESTAMP,
    CONSTRAINT fk_applications_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);

CREATE INDEX idx_orders_status ON orders(status);
CREATE INDEX idx_orders_poster_id ON orders(poster_id);
CREATE INDEX idx_applications_order_id ON applications(order_id);
CREATE INDEX idx_applications_status ON applications(status);
