CREATE TABLE IF NOT EXISTS data.actions (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    meta JSONB
);

CREATE TABLE IF NOT EXISTS data.resources (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    meta JSONB
);

CREATE TABLE IF NOT EXISTS data.resource_has_action (
    resource_id UUID NOT NULL REFERENCES data.resources(id) ON DELETE CASCADE,
    action_id   UUID NOT NULL REFERENCES data.actions(id) ON DELETE RESTRICT,
    PRIMARY KEY(resource_id, action_id)
);

CREATE TABLE IF NOT EXISTS data.permissions (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    role_id     UUID NOT NULL REFERENCES data.roles(id) ON DELETE CASCADE,
    resource_id UUID NOT NULL REFERENCES data.resources(id) ON DELETE CASCADE,
    action_id   UUID NOT NULL REFERENCES data.actions(id) ON DELETE CASCADE,

    CONSTRAINT uq__permissions__role_id__resource_id__action_id
        UNIQUE (role_id, resource_id, action_id)
);

CREATE INDEX IF NOT EXISTS idx__permissions__role_id
    ON data.permissions (role_id);
CREATE INDEX IF NOT EXISTS idx__permissions__resource_id
    ON data.permissions (resource_id);
CREATE INDEX IF NOT EXISTS idx__permissions__action_id
    ON data.permissions (action_id);
