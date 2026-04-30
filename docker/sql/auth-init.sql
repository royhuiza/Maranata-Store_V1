CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    rol VARCHAR(20) NOT NULL DEFAULT 'USER'
);

INSERT INTO usuarios (username, password, email, rol) VALUES 
('admin', 'admin123', 'admin@example.com', 'ADMIN'),
('usuario1', 'pass123', 'usuario1@example.com', 'USER')
ON CONFLICT (username) DO NOTHING;
