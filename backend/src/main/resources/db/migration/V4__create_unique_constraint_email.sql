ALTER TABLE usuarios RENAME TO users;

ALTER TABLE users RENAME COLUMN fecha_creacion TO date_creation;

ALTER TABLE users ADD CONSTRAINT uk_users_email UNIQUE (email);