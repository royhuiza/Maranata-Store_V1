-- Crear tabla de ventas
CREATE TABLE IF NOT EXISTS ventas (
    id BIGSERIAL PRIMARY KEY,
    codigo_venta VARCHAR(50) NOT NULL UNIQUE,
    cliente_id BIGINT NOT NULL,
    fecha_venta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10, 2) NOT NULL,
    iva DECIMAL(10, 2) NOT NULL,
    total DECIMAL(10, 2) NOT NULL,
    estado VARCHAR(20) DEFAULT 'COMPLETADA',
    metodo_pago VARCHAR(50),
    observaciones TEXT
);

-- Crear tabla de detalles de venta
CREATE TABLE IF NOT EXISTS venta_detalles (
    id BIGSERIAL PRIMARY KEY,
    venta_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INTEGER NOT NULL,
    precio_unitario DECIMAL(10, 2) NOT NULL,
    subtotal DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (venta_id) REFERENCES ventas(id) ON DELETE CASCADE
);

-- Insertar ventas de ejemplo
INSERT INTO ventas (codigo_venta, cliente_id, subtotal, iva, total, metodo_pago) VALUES 
('VENTA-001', 1, 35000.00, 6650.00, 41650.00, 'EFECTIVO'),
('VENTA-002', 2, 15000.00, 2850.00, 17850.00, 'TARJETA');

-- Insertar detalles de venta
INSERT INTO venta_detalles (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES 
((SELECT id FROM ventas WHERE codigo_venta='VENTA-001'), 1, 1, 35000.00, 35000.00),
((SELECT id FROM ventas WHERE codigo_venta='VENTA-002'), 2, 1, 15000.00, 15000.00);

-- Crear índices
CREATE INDEX idx_ventas_codigo ON ventas(codigo_venta);
CREATE INDEX idx_ventas_fecha ON ventas(fecha_venta);
CREATE INDEX idx_ventas_cliente ON ventas(cliente_id);
CREATE INDEX idx_ventas_estado ON ventas(estado);
CREATE INDEX idx_venta_detalles_venta ON venta_detalles(venta_id);