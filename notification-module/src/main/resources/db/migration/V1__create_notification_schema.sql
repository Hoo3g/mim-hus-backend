-- ============================================
-- V1__create_notification_schema.sql
-- ============================================

CREATE SCHEMA IF NOT EXISTS data;

-- ============================================
-- notifications table
-- ============================================
CREATE TABLE data.notifications (
    id VARCHAR(36) PRIMARY KEY,
    subject TEXT,
    body TEXT NOT NULL,
    recipient_id VARCHAR(36) NOT NULL,
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(50),
    status VARCHAR(20) NOT NULL,
    retry_attempt INTEGER DEFAULT 0,
    retry_count INTEGER DEFAULT 0,
    next_retry_time TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_notifications_status ON data.notifications(status);
CREATE INDEX idx_notifications_recipient_id ON data.notifications(recipient_id);
CREATE INDEX idx_notifications_created_at ON data.notifications(created_at);
CREATE INDEX idx_notifications_retry ON data.notifications(status, retry_count) WHERE status = 'FAILED';


-- ============================================
-- notification_templates table
-- ============================================
CREATE TABLE data.notification_templates (
    id VARCHAR(36) PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    channel VARCHAR(20) NOT NULL,
    subject_template TEXT,
    body_template TEXT NOT NULL,
    required_variables JSONB NOT NULL,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (type, channel)
);

CREATE INDEX idx_templates_type_channel ON data.notification_templates(type, channel);
CREATE INDEX idx_templates_active ON data.notification_templates(active);


-- ============================================
-- notification_subscriptions table
-- ============================================
CREATE TABLE data.notification_subscriptions (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    recipient_type VARCHAR(20) NOT NULL,
    education_level VARCHAR(20),
    subject VARCHAR(100),
    district VARCHAR(100),
    city VARCHAR(100),
    preferred_channels JSONB NOT NULL,
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_notified_at TIMESTAMP
);

CREATE INDEX idx_subscriptions_user ON data.notification_subscriptions(user_id);
CREATE INDEX idx_subscriptions_active ON data.notification_subscriptions(active);
CREATE INDEX idx_subscriptions_criteria ON data.notification_subscriptions(education_level, subject, city);
CREATE INDEX idx_subscriptions_last_notified ON data.notification_subscriptions(last_notified_at);


-- ============================================
-- notification_preferences table
-- ============================================
CREATE TABLE data.notification_preferences (
    user_id VARCHAR(36) NOT NULL,
    notification_type VARCHAR(50) NOT NULL,
    preferred_channel VARCHAR(20) NOT NULL,
    enabled BOOLEAN DEFAULT true,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, notification_type)
);

CREATE INDEX idx_preferences_user ON data.notification_preferences(user_id);


-- ============================================
-- notification_history table
-- ============================================
CREATE TABLE data.notification_history (
    id BIGSERIAL PRIMARY KEY,
    notification_id VARCHAR(36) NOT NULL,
    status VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    error_message TEXT
);

CREATE INDEX idx_history_notification ON data.notification_history(notification_id);
CREATE INDEX idx_history_changed_at ON data.notification_history(changed_at);
