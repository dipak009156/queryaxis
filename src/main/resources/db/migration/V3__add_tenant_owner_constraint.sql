ALTER TABLE users
ADD CONSTRAINT uq_users_tenant_id
UNIQUE (tenant_id, id);

ALTER TABLE tenants
ADD CONSTRAINT fk_tenant_owner
FOREIGN KEY (id, owner_user_id)
REFERENCES users (tenant_id, id);