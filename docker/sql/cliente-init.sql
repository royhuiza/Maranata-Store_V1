-- docker/sql/cliente-init.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE tipo_documento (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL UNIQUE,
    longitud INT NOT NULL
);

CREATE TABLE cliente (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    tipo_documento_id INT NOT NULL REFERENCES tipo_documento(id),
    numero_documento VARCHAR(15) NOT NULL UNIQUE,
    nombres VARCHAR(100),
    apellidos VARCHAR(100),
    email VARCHAR(150) UNIQUE,
    telefono VARCHAR(20),
    direccion TEXT,
    activo BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- DATOS INICIALES
INSERT INTO tipo_documento (nombre, longitud) VALUES
('DNI', 8),
('RUC', 11);

INSERT INTO cliente (
    tipo_documento_id, numero_documento,
    nombres, apellidos, email, telefono
) VALUES
(
    (SELECT id FROM tipo_documento WHERE nombre='DNI'),
    '12345678', 'Juan Carlos', 'Pérez López',
    'juan.perez@email.com', '987654321'
);

CREATE INDEX idx_cliente_documento ON cliente(numero_documento);