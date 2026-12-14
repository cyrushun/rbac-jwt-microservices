CREATE DATABASE user_db;
\c user_db;

CREATE TABLE user_profiles (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    full_name VARCHAR(100),
    email VARCHAR(100),
    address VARCHAR(255),
    department VARCHAR(50)
);

INSERT INTO user_profiles (username, full_name, email, address, department) VALUES
    ('alice', 'Alice Johnson', 'alice@example.com', '123 Main St, NY', 'Engineering'),
    ('bob', 'Bob Smith', 'bob@example.com', '456 Oak Ave, CA', 'Management');