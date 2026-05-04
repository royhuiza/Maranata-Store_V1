CREATE TABLE cliente (
    id SERIAL PRIMARY KEY,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(15) UNIQUE,
    telefono VARCHAR(20),
    email VARCHAR(100) UNIQUE,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE direccion (
    id SERIAL PRIMARY KEY,
    cliente_id INT NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    ciudad VARCHAR(100),
    departamento VARCHAR(100),
    referencia VARCHAR(150),

    CONSTRAINT fk_direccion_cliente
        FOREIGN KEY (cliente_id)
        REFERENCES cliente(id)
        ON DELETE CASCADE
);