CREATE TABLE IF NOT EXISTS data.groups (
    id UUID PRIMARY KEY,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    company_id UUID,
    code VARCHAR(255) NOT NULL,
    name TEXT,
    meta JSONB,

    CONSTRAINT fk_groups_company
        FOREIGN KEY (company_id)
        REFERENCES data.groups(id)
        ON DELETE RESTRICT,
    CONSTRAINT uq_groups_company_code
        UNIQUE (company_id, code)
);

CREATE INDEX IF NOT EXISTS idx__groups__company_id ON data.groups(company_id);

CREATE TABLE IF NOT EXISTS data.user_in_group (
    user_id UUID NOT NULL,
    group_id UUID NOT NULL,
    PRIMARY KEY (user_id, group_id),

    CONSTRAINT fk_user_in_group_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_in_group_group
        FOREIGN KEY (group_id)
        REFERENCES data.groups(id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx__user_in_group__group_id ON data.user_in_group(group_id);
CREATE INDEX IF NOT EXISTS idx__user_in_group__user_id ON data.user_in_group(user_id);
