CREATE TABLE notifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    channel         VARCHAR(20)     NOT NULL,
    recipient_id    VARCHAR(255)    NOT NULL,
    title           VARCHAR(500),
    body            TEXT            NOT NULL,
    data            JSONB,
    status          VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    error_message   TEXT,
    retry_count     INTEGER         NOT NULL DEFAULT 0,
    scheduled_at    TIMESTAMPTZ,
    sent_at         TIMESTAMPTZ,
    delivered_at    TIMESTAMPTZ,
    created_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ     NOT NULL DEFAULT now(),
    version         BIGINT          NOT NULL DEFAULT 0,

    CONSTRAINT chk_notification_channel CHECK (channel IN ('PUSH', 'SMS', 'EMAIL')),
    CONSTRAINT chk_notification_status  CHECK (status IN ('PENDING', 'SENDING', 'SENT', 'DELIVERED', 'FAILED'))
);

CREATE INDEX idx_notifications_recipient_id ON notifications (recipient_id);
CREATE INDEX idx_notifications_status       ON notifications (status);
CREATE INDEX idx_notifications_created_at   ON notifications (created_at DESC);
CREATE INDEX idx_notifications_channel      ON notifications (channel);
