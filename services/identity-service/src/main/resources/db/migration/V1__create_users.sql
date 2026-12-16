CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       email TEXT NOT NULL,
                       first_name TEXT NOT NULL,
                       last_name TEXT NOT NULL,
                       status VARCHAR(32) NOT NULL DEFAULT 'PENDING_VERIFICATION',
                       email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       last_login_at TIMESTAMPTZ,

                       CONSTRAINT chk_users_status CHECK (
                           status IN (
                                      'PENDING_VERIFICATION',
                                      'ACTIVE',
                                      'SUSPENDED',
                                      'DEACTIVATED'
                               )
                           ),

                       CONSTRAINT chk_users_email_not_empty CHECK (
                           length(btrim(email)) > 0
                           )
);

CREATE UNIQUE INDEX ux_users_normalized_email
    ON users (lower(btrim(email)));