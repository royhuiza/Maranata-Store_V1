-- docker/sql/ventas-init.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TYPE estado_venta AS ENUM ('PENDIENTE','CONFIRMADA','ENTREGADA','CANCELADA');
CREATE TYPE tipo_comprobante AS ENUM ('BOLETA','FACTURA','TICKET');

CREATE TABLE venta (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero_venta VARCHAR(20) NOT NULL UNIQUE,
    cliente_id UUID NOT NULL,
    estado estado_venta DEFAULT 'PENDIENTE',
    comprobante tipo_comprobante DEFAULT 'BOLETA',
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    igv DECIMAL(10,2) DEFAULT 0.00,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE detalle_venta (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    venta_id UUID NOT NULL REFERENCES venta(id) ON DELETE CASCADE,
    producto_id UUID NOT NULL,
    nombre_producto VARCHAR(200) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL
);

CREATE INDEX idx_venta_cliente ON venta(cliente_id);