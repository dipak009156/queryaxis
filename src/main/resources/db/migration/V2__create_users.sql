CREATE TABLE users (
                       id UUID PRIMARY KEY,
                       tenant_id UUID NOT NULL,
                       full_name VARCHAR(150) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(20) NOT NULL,
                       status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                       email_verified BOOLEAN NOT NULL DEFAULT FALSE,
                       must_change_password BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                       CONSTRAINT fk_users_tenant
                           FOREIGN KEY (tenant_id) REFERENCES tenants(id),

                       CONSTRAINT uq_tenant_email
                           UNIQUE (tenant_id, email),

                       CONSTRAINT chk_user_role
                           CHECK (role IN ('ADMIN', 'AUDITOR', 'USER')),

                       CONSTRAINT chk_user_status
                           CHECK (status IN ('PENDING', 'ACTIVE', 'SUSPENDED'))
);