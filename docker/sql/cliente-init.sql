-- Crear tabla de clientes
CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    apellido VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20),
    direccion TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    activo BOOLEAN DEFAULT TRUE
);

-- Insertar clientes de ejemplo
INSERT INTO clientes (nombre, apellido, email, telefono, direccion) VALUES 
('Juan', 'Pérez', 'juan.perez@email.com', '123456789', 'Calle Principal 123'),
('María', 'García', 'maria.garcia@email.com', '987654321', 'Avenida Central 456'),
('Carlos', 'López', 'carlos.lopez@email.com', '555123456', 'Plaza Mayor 789');

-- Crear índices
CREATE INDEX idx_clientes_email ON clientes(email);
CREATE INDEX idx_clientes_nombre_apellido ON clientes(nombre, apellido);