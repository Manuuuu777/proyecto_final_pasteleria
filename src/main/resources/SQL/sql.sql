-- ====================================
-- CREACIÓN DE BASE DE DATOS PASTELERÍA
-- PostgreSQL Database
-- ====================================

-- Configuración inicial
SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

-- ====================================
-- CREACIÓN DE TABLAS
-- ====================================

-- Tabla: roles
CREATE TABLE roles (
                       id_rol SERIAL PRIMARY KEY,
                       nombre VARCHAR(30) NOT NULL UNIQUE,
                       descripcion TEXT,
                       CONSTRAINT roles_nombre_check CHECK (nombre IN ('admin', 'cajero', 'repartidor', 'cliente'))
);

-- Tabla: usuarios
CREATE TABLE usuarios (
                          id_usuario SERIAL PRIMARY KEY,
                          nombre VARCHAR(100) NOT NULL,
                          usuario VARCHAR(50) NOT NULL UNIQUE,
                          contrasena VARCHAR(250) NOT NULL,
                          correo VARCHAR(100) NOT NULL UNIQUE,
                          telefono VARCHAR(20),
                          fecha_registro DATE DEFAULT CURRENT_DATE,
                          id_rol INTEGER REFERENCES roles(id_rol),
                          sueldo NUMERIC(8,2)
);

-- Tabla: metodos_pago
CREATE TABLE metodos_pago (
                              id_metodo_pago SERIAL PRIMARY KEY,
                              nombre VARCHAR(30) NOT NULL UNIQUE,
                              CONSTRAINT metodos_pago_nombre_check CHECK (nombre IN ('Efectivo', 'Tarjeta', 'Transferencia', 'QR', 'Crédito'))
);

-- Tabla: tamanos
CREATE TABLE tamanos (
                         id_tamano SERIAL PRIMARY KEY,
                         nombre VARCHAR(20) NOT NULL UNIQUE,
                         factor_precio NUMERIC(4,2) DEFAULT 1.00,
                         CONSTRAINT tamanos_nombre_check CHECK (nombre IN ('Pequeño', 'Mediano', 'Grande'))
);

-- Tabla: productos
CREATE TABLE productos (
                           id_producto SERIAL PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           tipo VARCHAR(50) NOT NULL,
                           sabor VARCHAR(50) NOT NULL,
                           precio_base NUMERIC(8,2) NOT NULL,
                           imagen_url TEXT,
                           descripcion TEXT,
                           stock INTEGER DEFAULT 0,
                           CONSTRAINT productos_stock_check CHECK (stock >= 0)
);

-- Tabla: pedidos
CREATE TABLE pedidos (
                         id_pedido SERIAL PRIMARY KEY,
                         id_usuario INTEGER REFERENCES usuarios(id_usuario),
                         fecha_pedido TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         fecha_entrega DATE NOT NULL,
                         estado VARCHAR(30) DEFAULT 'En preparación',
                         tipo VARCHAR(20),
                         nota_personal TEXT,
                         direccion_entrega TEXT,
                         CONSTRAINT pedidos_tipo_check CHECK (tipo IN ('Pedido', 'Reserva'))
);

-- Tabla: detalle_pedido
CREATE TABLE detalle_pedido (
                                id_detalle SERIAL PRIMARY KEY,
                                id_pedido INTEGER REFERENCES pedidos(id_pedido) ON DELETE CASCADE,
                                id_producto INTEGER REFERENCES productos(id_producto),
                                id_tamano INTEGER REFERENCES tamanos(id_tamano),
                                cantidad INTEGER NOT NULL,
                                precio_unitario NUMERIC(8,2) NOT NULL,
                                CONSTRAINT detalle_pedido_cantidad_check CHECK (cantidad > 0)
);

-- Tabla: historial_estado
CREATE TABLE historial_estado (
                                  id_historial SERIAL PRIMARY KEY,
                                  id_pedido INTEGER REFERENCES pedidos(id_pedido) ON DELETE CASCADE,
                                  estado_anterior VARCHAR(30),
                                  estado_nuevo VARCHAR(30),
                                  fecha_cambio TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla: proveedores
CREATE TABLE proveedores (
                             id_proveedor SERIAL PRIMARY KEY,
                             nombre VARCHAR(100) NOT NULL,
                             contacto VARCHAR(100),
                             telefono VARCHAR(20),
                             correo VARCHAR(100),
                             direccion TEXT,
                             fecha_registro DATE DEFAULT CURRENT_DATE,
                             activo BOOLEAN DEFAULT TRUE
);

-- Tabla: historial_compras
CREATE TABLE historial_compras (
                                   id_compra SERIAL PRIMARY KEY,
                                   id_proveedor INTEGER REFERENCES proveedores(id_proveedor),
                                   id_producto INTEGER REFERENCES productos(id_producto),
                                   cantidad INTEGER NOT NULL,
                                   precio_unitario NUMERIC(8,2) NOT NULL,
                                   fecha_compra DATE DEFAULT CURRENT_DATE,
                                   CONSTRAINT historial_compras_cantidad_check CHECK (cantidad > 0)
);

-- Tabla: tipos_gasto
CREATE TABLE tipos_gasto (
                             id_tipo_gasto SERIAL PRIMARY KEY,
                             nombre VARCHAR(50) NOT NULL UNIQUE,
                             CONSTRAINT tipos_gasto_nombre_check CHECK (nombre IN ('Luz', 'Agua', 'Sueldos', 'Compras de productos'))
);

-- Tabla: empresas
CREATE TABLE empresas (
                          id_empresa SERIAL PRIMARY KEY,
                          nombre VARCHAR(100) NOT NULL UNIQUE,
                          contacto VARCHAR(100),
                          telefono VARCHAR(20),
                          correo VARCHAR(100),
                          direccion TEXT
);

-- Tabla: gastos
CREATE TABLE gastos (
                        id_gasto SERIAL PRIMARY KEY,
                        id_tipo_gasto INTEGER REFERENCES tipos_gasto(id_tipo_gasto),
                        id_empresa INTEGER REFERENCES empresas(id_empresa),
                        monto NUMERIC(10,2) NOT NULL,
                        fecha_gasto DATE DEFAULT CURRENT_DATE
);

-- Tabla: historial_ventas
CREATE TABLE historial_ventas (
                                  id_venta SERIAL PRIMARY KEY,
                                  id_pedido INTEGER REFERENCES pedidos(id_pedido) ON DELETE CASCADE,
                                  fecha_venta TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                  total NUMERIC(10,2) NOT NULL,
                                  id_metodo_pago INTEGER REFERENCES metodos_pago(id_metodo_pago)
);

-- ====================================
-- CREACIÓN DE VISTAS
-- ====================================

-- Vista: ventas mensuales
CREATE VIEW vista_ventas_mensuales AS
SELECT
    DATE_TRUNC('month', fecha_venta) AS mes,
    SUM(total) AS total_ventas
FROM historial_ventas
GROUP BY DATE_TRUNC('month', fecha_venta)
ORDER BY DATE_TRUNC('month', fecha_venta);

-- Vista: stock bajo
CREATE VIEW vista_stock_bajo AS
SELECT
    id_producto,
    nombre,
    stock
FROM productos
WHERE stock < 5;

-- Vista: historial de pedidos por cliente
CREATE VIEW vista_historial_pedidos_por_cliente AS
SELECT
    u.id_usuario AS id_cliente,
    u.nombre AS nombre_cliente,
    u.correo,
    p.id_pedido,
    p.fecha_pedido,
    p.fecha_entrega,
    p.estado,
    p.tipo,
    p.nota_personal,
    p.direccion_entrega,
    SUM(dp.cantidad * dp.precio_unitario) AS total_pedido
FROM usuarios u
         JOIN roles r ON u.id_rol = r.id_rol
         JOIN pedidos p ON u.id_usuario = p.id_usuario
         LEFT JOIN detalle_pedido dp ON p.id_pedido = dp.id_pedido
WHERE r.nombre = 'cliente'
GROUP BY u.id_usuario, u.nombre, u.correo, p.id_pedido, p.fecha_pedido,
         p.fecha_entrega, p.estado, p.tipo, p.nota_personal, p.direccion_entrega
ORDER BY u.nombre, p.fecha_pedido DESC;

-- ====================================
-- INSERCIÓN DE DATOS INICIALES
-- ====================================

-- Insertar roles
INSERT INTO roles (nombre, descripcion) VALUES
                                            ('admin', 'Administrador del sistema'),
                                            ('cajero', 'Encargado de ventas y cobros'),
                                            ('repartidor', 'Responsable de entregas'),
                                            ('cliente', 'Usuario externo que realiza pedidos');

-- Insertar métodos de pago
INSERT INTO metodos_pago (nombre) VALUES
                                      ('Efectivo'),
                                      ('Tarjeta'),
                                      ('Transferencia'),
                                      ('QR'),
                                      ('Crédito');

-- Insertar tamaños
INSERT INTO tamanos (nombre, factor_precio) VALUES
                                                ('Pequeño', 0.80),
                                                ('Mediano', 1.00),
                                                ('Grande', 1.30);

-- Insertar tipos de gasto
INSERT INTO tipos_gasto (nombre) VALUES
                                     ('Luz'),
                                     ('Agua'),
                                     ('Sueldos'),
                                     ('Compras de productos');

-- Usuarios con contraseña encriptada = admin
INSERT INTO usuarios (nombre, usuario, contrasena, correo, telefono, id_rol, sueldo) VALUES
('Laura Méndez', 'laura_admin', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'laura@pasteleria.com', '7000-1111', 1, 900.00),
('Carlos Ruiz', 'carlos_cajero', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'carlos@pasteleria.com', '7000-2222', 2, 600.00),
('Ana Torres', 'ana_reparto', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'ana@pasteleria.com', '7000-3333', 3, 550.00),
('Daniela Cruz', 'daniela_cruz', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'daniela@example.com', '7011-2222', 4, NULL),
('Luis Mejía', 'luis_mejia', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'luis@example.com', '7899-3333', 4, NULL),
('Sofía Ramírez', 'sofia_ramirez', 'jGl25bVBBBW96Qi9Te4V37Fnqchz/Eu4qB9vKrRIqRg=', 'sofia@example.com', '7455-4444', 4, NULL);

-- Insertar productos
INSERT INTO productos (nombre, tipo, sabor, precio_base, imagen_url, descripcion, stock) VALUES
                                                                                             ('Pastel Clásico', 'Cumpleaños', 'Vainilla', 15.00, 'img/clasico.jpg', 'Decoración básica', 10),
                                                                                             ('Pastel Gamer', 'Personalizado', 'Fresa', 25.00, 'img/gamer.jpg', 'Diseño temático', 5),
                                                                                             ('Pastel de Boda', 'Boda', 'Chocolate', 45.00, 'img/boda.jpg', 'Decoración elegante', 3);

-- Insertar proveedores
INSERT INTO proveedores (nombre, contacto, telefono, correo, direccion) VALUES
                                                                            ('Distribuidora Dulce Sabor', 'Laura Méndez', '7123-4567', 'dulcesabor@proveedores.com', 'Av. Central #45'),
                                                                            ('Pasteles y Más S.A.', 'Carlos Ramírez', '7894-3210', 'ventas@pastelesymas.com', 'Zona Industrial, local 12');

-- Insertar empresas
INSERT INTO empresas (nombre, contacto, telefono, correo, direccion) VALUES
                                                                         ('AES El Salvador', 'Atención Clientes', '2222-3333', 'clientes@aes.com.sv', 'Av. Roosevelt #101'),
                                                                         ('ANDA', 'Servicio al Cliente', '2233-4455', 'info@anda.gob.sv', 'Calle Modelo #202'),
                                                                         ('Distribuidora Dulce Sabor', 'Laura Méndez', '7123-4567', 'dulcesabor@proveedores.com', 'Av. Central #45');

-- Insertar pedidos
INSERT INTO pedidos (id_usuario, fecha_entrega, estado, tipo, nota_personal, direccion_entrega) VALUES
                                                                                                    (4, '2025-12-05', 'En preparación', 'Pedido', 'Pastel para aniversario', 'Colonia San Luis, casa #8'),
                                                                                                    (5, '2025-12-10', 'Listo', 'Reserva', 'Pastel de boda', 'Residencial El Prado, bloque C'),
                                                                                                    (6, '2025-12-15', 'Entregado', 'Pedido', 'Pastel gamer para mi hijo', 'Calle El Ángel, #23');

-- Insertar detalle de pedidos
INSERT INTO detalle_pedido (id_pedido, id_producto, id_tamano, cantidad, precio_unitario) VALUES
                                                                                              (1, 1, 2, 1, 15.00),
                                                                                              (2, 3, 3, 1, 58.50),
                                                                                              (3, 2, 2, 1, 25.00);

-- Insertar historial de estados
INSERT INTO historial_estado (id_pedido, estado_anterior, estado_nuevo) VALUES
                                                                            (2, 'En preparación', 'Listo'),
                                                                            (3, 'Listo', 'Entregado');

-- Insertar historial de compras
INSERT INTO historial_compras (id_proveedor, id_producto, cantidad, precio_unitario) VALUES
                                                                                         (1, 1, 5, 12.00),
                                                                                         (2, 2, 3, 20.00);

-- Insertar gastos
INSERT INTO gastos (id_tipo_gasto, id_empresa, monto, fecha_gasto) VALUES
                                                                       (1, 1, 120.50, '2025-11-01'),
                                                                       (2, 2, 85.75, '2025-11-01'),
                                                                       (4, 3, 300.00, '2025-11-10');

-- Insertar historial de ventas
INSERT INTO historial_ventas (id_pedido, total, id_metodo_pago, fecha_venta) VALUES
                                                                                 (2, 58.50, 2, '2025-12-10 14:00:00'),
                                                                                 (3, 25.00, 1, '2025-12-15 09:30:00');

