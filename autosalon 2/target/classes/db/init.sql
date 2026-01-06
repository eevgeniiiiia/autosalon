-- =========================
-- РОЛИ ПОЛЬЗОВАТЕЛЕЙ
-- =========================
CREATE TABLE roles (
    id SERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- =========================
-- ПОЛЬЗОВАТЕЛИ
-- =========================
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT FALSE,
    role_id INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_role
        FOREIGN KEY (role_id)
        REFERENCES roles(id)
);

alter table users
    add full_name varchar default 255;

-- =========================
-- МАРКИ АВТОМОБИЛЕЙ
-- =========================
CREATE TABLE car_brands (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- =========================
-- АВТОМОБИЛИ
-- =========================
CREATE TABLE cars (
    id SERIAL PRIMARY KEY,
    brand_id INTEGER NOT NULL,
    model VARCHAR(100) NOT NULL,
    vin VARCHAR(17) NOT NULL UNIQUE,
    production_year INTEGER NOT NULL,
    price NUMERIC(12,2) NOT NULL,
    is_sold BOOLEAN NOT NULL DEFAULT FALSE,

    CONSTRAINT fk_car_brand
        FOREIGN KEY (brand_id)
        REFERENCES car_brands(id)
);

-- =========================
-- ПРОДАЖИ
-- =========================
CREATE TABLE sales (
    id SERIAL PRIMARY KEY,
    car_id INTEGER NOT NULL UNIQUE,
    user_id INTEGER NOT NULL,
    sale_date DATE NOT NULL,
    sale_price NUMERIC(12,2) NOT NULL,

    CONSTRAINT fk_sale_car
        FOREIGN KEY (car_id)
        REFERENCES cars(id),

    CONSTRAINT fk_sale_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
);

-- =========================
-- ТЕХНИЧЕСКОЕ ОБСЛУЖИВАНИЕ
-- =========================
CREATE TABLE maintenance (
    id SERIAL PRIMARY KEY,
    car_id INTEGER NOT NULL,
    service_date DATE NOT NULL,
    description TEXT NOT NULL,
    mileage INTEGER NOT NULL,
    cost NUMERIC(10,2),

    CONSTRAINT fk_maintenance_car
        FOREIGN KEY (car_id)
        REFERENCES cars(id)
);
