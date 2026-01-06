-- =========================
-- РОЛИ
-- =========================
INSERT INTO roles (name) VALUES
('ADMIN'),
('EMPLOYEE'),
('GUEST');

-- =========================
-- ПОЛЬЗОВАТЕЛИ
-- =========================
INSERT INTO users (login, password_hash, email, is_active, role_id, created_at, full_name)
VALUES
('admin', 'admin123', 'admin@autosalon.by', TRUE, 1, NOW(), 'Иванов И.И.'),
('employee1', 'emp123', 'employee1@autosalon.by', TRUE, 2, NOW(), ''),
('guest1', 'guest123', 'guest1@autosalon.by', TRUE, 3, NOW(), 'Петров П.П.'),
('client2', 'guest123', 'guest2@autosalon.by', TRUE, 3, NOW(), 'Лисицын В.А.'),
('client3', 'guest123', 'guest1@autosalon.by', TRUE, 3, NOW(), 'Антонюк А.В.');

-- =========================
-- МАРКИ АВТО
-- =========================
INSERT INTO car_brands (name) VALUES
('BMW'),
('Toyota'),
('Mercedes'),
('Audi');

-- =========================
-- АВТОМОБИЛИ
-- =========================
INSERT INTO cars (brand_id, model, vin, production_year, price, is_sold)
VALUES
(1, 'X5', 'WBX12345678901234', 2022, 65000.00, FALSE),
(2, 'Corolla', 'JT123456789012345', 2023, 22000.00, FALSE),
(3, 'E-Class', 'WDB12345678901234', 2021, 48000.00, TRUE),
(4, 'A6', 'WAU12345678901234', 2022, 55000.00, FALSE);

-- =========================
-- ПРОДАЖИ
-- =========================
INSERT INTO sales (car_id, user_id, sale_date, sale_price)
VALUES
(3, 2, '2025-11-01', 47000.00);

-- =========================
-- ТЕХОБСЛУЖИВАНИЕ
-- =========================
INSERT INTO maintenance (car_id, service_date, description, mileage, cost)
VALUES
(3, '2025-11-15', 'Замена масла и фильтров', 12000, 200.00),
(3, '2025-12-01', 'Проверка тормозной системы', 13000, 150.00);
