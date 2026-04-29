-- docker/sql/producto-init.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE categoria (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE producto (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    categoria_id INT NOT NULL REFERENCES categoria(id),
    precio_venta DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    activo BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- DATOS INICIALES
INSERT INTO categoria (nombre) VALUES
('Escritura'), ('Cuadernos'), ('Papel');

INSERT INTO producto (
    codigo, nombre, descripcion,
    categoria_id, precio_venta, stock
) VALUES
('LAP-001','Lapicero BIC Azul','Lapicero tinta azul 1.0mm',
 (SELECT id FROM categoria WHERE nombre='Escritura'), 0.50, 200),
('CUA-001','Cuaderno A4 Cuadriculado','Cuaderno A4 100 hojas',
 (SELECT id FROM categoria WHERE nombre='Cuadernos'), 6.50, 80);

CREATE INDEX idx_producto_codigo ON producto(codigo);