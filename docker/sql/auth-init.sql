-- docker/sql/auth-init.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE rol (
    id   SERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE usuario (
    id           UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre       VARCHAR(100) NOT NULL,
    apellido     VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,
    rol_id       INT NOT NULL REFERENCES rol(id),
    activo       BOOLEAN DEFAULT true,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- DATOS INICIALES
INSERT INTO rol (nombre) VALUES
('ADMIN'),
('VENDEDOR'),
('ALMACENERO'),
('CLIENTE');

-- Password: Admin123! (hasheada con BCrypt)
INSERT INTO usuario (nombre, apellido, email, password, rol_id)
VALUES (
    'Admin','Sistema','admin@maranata.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    (SELECT id FROM rol WHERE nombre='ADMIN')
);

-- Password: Vendedor123!
INSERT INTO usuario (nombre, apellido, email, password, rol_id)
VALUES (
    'Juan','Vendedor','juan@maranata.com',
    '$2a$10$tJcFq/9P7v3gJt.1aA3W3.zJ7.1s.K7a.L2.Z3.B3c.F4.D5.E6.G', -- Reemplaza con una pass hasheada real
    (SELECT id FROM rol WHERE nombre='VENDEDOR')
);

CREATE INDEX idx_usuario_email ON usuario(email);