-- ============================================================
-- LGMS (Lead Generation & Management System) — Full Schema
-- Run this entire script once in Supabase SQL Editor
-- ============================================================

-- USERS
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- CATEGORIES (master data)
CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- COUNTRIES (master data)
CREATE TABLE countries (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    code VARCHAR(10) NOT NULL UNIQUE
);

-- LEADS
CREATE TABLE leads (
    id BIGSERIAL PRIMARY KEY,
    business_name VARCHAR(255) NOT NULL,
    category_id BIGINT REFERENCES categories(id),
    country_id BIGINT REFERENCES countries(id),
    city VARCHAR(100),
    address VARCHAR(255),
    phone VARCHAR(50),
    email VARCHAR(255),
    website VARCHAR(255),
    linkedin_url VARCHAR(255),
    maps_url VARCHAR(255),

    contact_name VARCHAR(150),
    contact_position VARCHAR(150),
    contact_linkedin_url VARCHAR(255),

    marketing_job_title VARCHAR(150),
    marketing_email VARCHAR(255),
    marketing_linkedin_url VARCHAR(255),

    rating NUMERIC(2,1),
    reviews_count INTEGER,
    source VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    assigned_to BIGINT REFERENCES users(id),
    notes TEXT,
    tags VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- LEAD ACTIVITY LOG (audit trail / timeline)
CREATE TABLE lead_activity_log (
    id BIGSERIAL PRIMARY KEY,
    lead_id BIGINT NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id),
    action VARCHAR(50) NOT NULL,
    notes TEXT,
    timestamp TIMESTAMP NOT NULL
);

-- LEAD ASSIGNMENTS (many-to-many: multiple agents can be assigned to one lead)
CREATE TABLE lead_assignments (
    id BIGSERIAL PRIMARY KEY,
    lead_id BIGINT NOT NULL REFERENCES leads(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    assigned_at TIMESTAMP NOT NULL,
    UNIQUE(lead_id, user_id)
);

-- ============================================================
-- Done. After running this, your database is ready for the app.
-- ============================================================
