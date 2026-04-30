-- Crear tabla de roles
CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE,
    descripcion VARCHAR(255)
);

-- Crear tabla de usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Crear tabla de relación usuario-roles
CREATE TABLE IF NOT EXISTS usuario_roles (
    usuario_id BIGINT NOT NULL,
    rol_id BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, rol_id),
    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    FOREIGN KEY (rol_id) REFERENCES roles(id) ON DELETE CASCADE
);

-- Insertar roles por defecto
INSERT INTO roles (nombre, descripcion) VALUES 
('ROLE_ADMIN', 'Administrador del sistema'),
('ROLE_USER', 'Usuario normal'),
('ROLE_VENDEDOR', 'Vendedor');

-- Insertar usuario admin por defecto (password: admin123 - encriptado con BCrypt)
INSERT INTO usuarios (username, email, password, nombre_completo) VALUES 
('admin', 'admin@maranata.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5E4', 'Administrador del Sistema');

-- Asignar rol admin al usuario admin
INSERT INTO usuario_roles (usuario_id, rol_id) VALUES 
((SELECT id FROM usuarios WHERE username='admin'), (SELECT id FROM roles WHERE nombre='ROLE_ADMIN'));

-- Crear índices
CREATE INDEX idx_usuarios_username ON usuarios(username);
CREATE INDEX idx_usuarios_email ON usuarios(email);