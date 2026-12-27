CREATE TABLE tenants (
                         id UUID PRIMARY KEY,
                         name VARCHAR(150) NOT NULL,
                         organization_code VARCHAR(50) NOT NULL UNIQUE,
                         owner_user_id UUID,
                         is_active BOOLEAN NOT NULL DEFAULT TRUE,
                         created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);