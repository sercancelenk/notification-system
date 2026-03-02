CREATE TABLE device_tokens (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     VARCHAR(255)    NOT NULL,
    token       VARCHAR(500)    NOT NULL,
    platform    VARCHAR(20)     NOT NULL,
    active      BOOLEAN         NOT NULL DEFAULT true,
    created_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at  TIMESTAMPTZ     NOT NULL DEFAULT now(),

    CONSTRAINT uq_device_token  UNIQUE (token),
    CONSTRAINT chk_platform     CHECK (platform IN ('ANDROID', 'IOS'))
);

CREATE INDEX idx_device_tokens_user_id  ON device_tokens (user_id);
CREATE INDEX idx_device_tokens_active   ON device_tokens (user_id, active) WHERE active = true;
