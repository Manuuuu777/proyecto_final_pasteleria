CREATE TABLE IF NOT EXISTS usuarios (
    id SERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    telefono VARCHAR(20),
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) DEFAULT 'CLIENTE',
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

INSERT INTO usuarios (nombre, email, password, rol)
VALUES ('Admin', 'admin@pasteleria.com', 'admin123', 'ADMIN')
    ON CONFLICT (email) DO NOTHING;
