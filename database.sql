-- Варіант №6: Інформаційна система реєстрації та усунення дефектів дорожньої інфраструктури
-- Структура БД відповідає рисунку 2.2 та таблиці 2.2 пояснювальної записки.
DROP DATABASE IF EXISTS road_defects;
CREATE DATABASE road_defects CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE road_defects;

-- 1. Локація (ділянка дорожньої мережі)
CREATE TABLE location (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    code     VARCHAR(40)  NOT NULL,
    street   VARCHAR(160) NOT NULL,
    district VARCHAR(120) NOT NULL
);

-- 2. Бригада
CREATE TABLE crew (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(120) NOT NULL,
    specialization VARCHAR(120) NOT NULL
);

-- 3. Дефект (об'єкт життєвого циклу: REPORTED -> VERIFIED -> REPAIR_PLANNED -> FIXED)
CREATE TABLE defect (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    location_id      BIGINT       NOT NULL,
    defect_type      VARCHAR(80)  NOT NULL,
    traffic_per_day  DOUBLE       NOT NULL,
    capacity_per_day DOUBLE       NOT NULL,
    severity_score   DOUBLE       NOT NULL,  -- F2
    accident_score   DOUBLE       NOT NULL,  -- F3
    state            VARCHAR(30)  NOT NULL,
    f1               DOUBLE       NOT NULL,
    priority_index   DOUBLE       NOT NULL,
    FOREIGN KEY (location_id) REFERENCES location(id)
);

-- 4. Наряд на роботи
CREATE TABLE work_order (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    defect_id    BIGINT       NOT NULL,
    crew_id      BIGINT       NOT NULL,
    description  VARCHAR(500) NOT NULL,
    planned_date VARCHAR(10),
    FOREIGN KEY (defect_id) REFERENCES defect(id),
    FOREIGN KEY (crew_id)   REFERENCES crew(id)
);

-- Початкові демонстраційні дані
INSERT INTO location (code, street, district) VALUES
('LOC-01', 'вул. Соборності', 'Київський'),
('LOC-02', 'вул. Європейська', 'Шевченківський');

INSERT INTO crew (name, specialization) VALUES
('Бригада №1', 'Ямковий ремонт'),
('Бригада №2', 'Дорожня розмітка');

-- F1 = trafficPerDay / capacityPerDay * 100; I = 0.40*F1 + 0.35*F2 + 0.25*F3
INSERT INTO defect
(location_id, defect_type, traffic_per_day, capacity_per_day,
 severity_score, accident_score, state, f1, priority_index)
VALUES
(1, 'Вибоїна',             12000, 20000, 70, 55, 'REPORTED', 60.0, 62.25),
(2, 'Просідання покриття',  6000, 20000, 40, 35, 'REPORTED', 30.0, 34.75);

INSERT INTO work_order (defect_id, crew_id, description, planned_date) VALUES
(1, 1, 'Ямковий ремонт покриття', '2026-11-15'),
(2, 1, 'Відновлення ділянки з просіданням', '2026-11-22');
