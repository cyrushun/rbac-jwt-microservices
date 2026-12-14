CREATE DATABASE auth_db;
\c auth_db;

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE permissions (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(100) UNIQUE NOT NULL
);

CREATE TABLE user_roles (
    user_id BIGINT REFERENCES users(id) ON DELETE CASCADE,
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE role_permissions (
    role_id BIGINT REFERENCES roles(id) ON DELETE CASCADE,
    permission_id BIGINT REFERENCES permissions(id) ON DELETE CASCADE,
    PRIMARY KEY (role_id, permission_id)
);

-- Seed data: Alice (customer) and Bob (admin)
INSERT INTO users (username, password) VALUES
    ('alice', '$2a$10$dummyHashForAlice'),
    ('bob', '$2a$10$dummyHashForBob');

INSERT INTO roles (name) VALUES ('CUSTOMER'), ('ADMIN');

INSERT INTO permissions (code) VALUES
    ('user:read'), ('user:write'),
    ('order:create'), ('order:read'),
    ('report:generate'), ('report:export');

-- Alice: Customer with order and user permissions
INSERT INTO user_roles VALUES (1, 1);
INSERT INTO role_permissions VALUES
    (1, 1), (1, 2), (1, 3), (1, 4);

-- Bob: Admin with all permissions
INSERT INTO user_roles VALUES (2, 2);
INSERT INTO role_permissions VALUES
    (2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6);
 
