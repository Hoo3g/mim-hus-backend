
CREATE TABLE IF NOT EXISTS data.roles (
    id UUID PRIMARY KEY,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    code VARCHAR(100) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    meta JSONB
);

CREATE TABLE IF NOT EXISTS data.user_has_role (
    user_id UUID NOT NULL,
    role_id UUID NOT NULL,
    PRIMARY KEY(user_id, role_id)
);
CREATE INDEX IF NOT EXISTS idx__user_has_role__user_id ON data.user_has_role(user_id);
CREATE INDEX IF NOT EXISTS idx__user_has_role__role_id ON data.user_has_role(role_id);

--CREATE TABLE IF NOT EXISTS data.group_has_role (
--    group_id UUID NOT NULL REFERENCES data.groups(id) ON DELETE CASCADE,
--    role_id UUID NOT NULL REFERENCES data.roles(id) ON DELETE CASCADE,
--    PRIMARY KEY (group_id, role_id)
--);
--CREATE INDEX IF NOT EXISTS idx__group_has_role__group_id ON data.group_has_role(group_id);
--CREATE INDEX IF NOT EXISTS idx__group_has_role__role_id ON data.group_has_role(role_id);
