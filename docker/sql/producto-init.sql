-- Crear tabla de categorías
CREATE TABLE IF NOT EXISTS categorias (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT
);

-- Crear tabla de productos
CREATE TABLE IF NOT EXISTS productos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(200) NOT NULL,
    descripcion TEXT,
    precio DECIMAL(10, 2) NOT NULL,
    stock INTEGER NOT NULL DEFAULT 0,
    categoria_id BIGINT,
    activo BOOLEAN DEFAULT TRUE,
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);

-- Insertar categorías
INSERT INTO categorias (nombre, descripcion) VALUES 
('Biblias', 'Biblias en diferentes versiones y formatos'),
('Libros Cristianos', 'Libros de temática cristiana'),
('Música Cristiana', 'CDs y DVDs de música cristiana'),
('Regalos Cristianos', 'Artículos y regalos cristianos');

-- Insertar productos de ejemplo
INSERT INTO productos (codigo, nombre, descripcion, precio, stock, categoria_id) VALUES 
('BIB-001', 'Biblia Reina Valera 1960', 'Biblia Reina Valera 1960 en tapa dura', 35000.00, 50, 
 (SELECT id FROM categorias WHERE nombre='Biblias')),
('LIB-001', 'El Poder de la Oración', 'Libro sobre el poder de la oración', 15000.00, 30, 
 (SELECT id FROM categorias WHERE nombre='Libros Cristianos')),
('MUS-001', 'Álbum de Adoración', 'CD con los mejores temas de adoración', 12000.00, 20, 
 (SELECT id FROM categorias WHERE nombre='Música Cristiana'));

-- Crear índices
CREATE INDEX idx_productos_codigo ON productos(codigo);
CREATE INDEX idx_productos_nombre ON productos(nombre);
CREATE INDEX idx_productos_categoria ON productos(categoria_id);