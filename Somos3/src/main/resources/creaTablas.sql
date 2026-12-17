-- CREACION DE USUARIOS

DROP USER IF EXISTS 'usuario_somos3'@'localhost';
CREATE USER 'usuario_somos3'@'localhost'
IDENTIFIED BY 'usuario_contra3';

DROP USER IF EXISTS 'admin_somos3'@'localhost';
CREATE USER 'admin_somos3'@'localhost'
IDENTIFIED BY 'admin_contra3';

-- CREACION DE LA BD

DROP DATABASE IF EXISTS somos3_bd;
CREATE DATABASE somos3_bd;
GRANT ALL PRIVILEGES ON somos3_bd.*
TO 'admin_somos3'@'localhost';
FLUSH PRIVILEGES;
USE somos3_bd;

-- TABLA USUARIO
CREATE TABLE USUARIO(
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    correo VARCHAR(150) NOT NULL UNIQUE,
    contrasena VARCHAR(255) NOT NULL,
    rol VARCHAR(25) NOT NULL DEFAULT 'CLIENTE',
    estado BOOLEAN DEFAULT TRUE,
    -- Si no es NULL, la cuenta espera activación por correo (guarda el hash de la clave del enlace)
    token_activacion VARCHAR(255) NULL
);

-- TABLA CATEGORIA
CREATE TABLE CATEGORIA(
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    descripcion VARCHAR(255),
    ruta_imagen VARCHAR(1024),
    estado BOOLEAN DEFAULT TRUE
);

-- TABLA PRODUCTO
CREATE TABLE PRODUCTO(
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    precio DECIMAL(10,2) NOT NULL,
    ruta_imagen VARCHAR(1024),
    estado BOOLEAN DEFAULT TRUE,
    -- Precio rebajado (NULL = sin oferta). Debe ser menor que 'precio'.
    precio_oferta DECIMAL(10,2) NULL,
    -- NULL, NUEVO o TEMPORADA (se usan en la pantalla principal)
    etiqueta VARCHAR(20) NULL,
    id_categoria INT NOT NULL,
    FOREIGN KEY (id_categoria) REFERENCES CATEGORIA(id_categoria)
);

-- TABLA PRODUCTO_TALLA (tallas de cada producto, con sus existencias)
CREATE TABLE PRODUCTO_TALLA(
    id_producto_talla INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT NOT NULL,
    talla VARCHAR(20) NOT NULL,
    existencias INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_producto) REFERENCES PRODUCTO(id_producto) ON DELETE CASCADE,
    UNIQUE (id_producto, talla)
);

-- TABLA PEDIDO
CREATE TABLE PEDIDO(
    id_pedido INT AUTO_INCREMENT PRIMARY KEY,
    fecha_pedido DATETIME DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10,2) NOT NULL DEFAULT 0,
    costo_envio DECIMAL(10,2) NOT NULL DEFAULT 0,
    total DECIMAL(10,2) NOT NULL,
    -- 'EFECTIVO' o 'TARJETA' 
    metodo_pago VARCHAR(20) NOT NULL DEFAULT 'EFECTIVO',
    estado VARCHAR(25) DEFAULT 'Pendiente',
    id_usuario INT NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES USUARIO(id_usuario)
);

-- TABLA DIRECCION
CREATE TABLE DIRECCION(
    id_direccion INT AUTO_INCREMENT PRIMARY KEY,
    provincia VARCHAR(50) NOT NULL,
    canton VARCHAR(50) NOT NULL,
    direccion_exacta VARCHAR(255) NOT NULL,
    codigo_postal VARCHAR(15),
    id_usuario INT NOT NULL,
    FOREIGN KEY (id_usuario) REFERENCES USUARIO(id_usuario)
);

-- TABLA PAGO
CREATE TABLE PAGO(
    id_pago INT AUTO_INCREMENT PRIMARY KEY,
    metodo_pago VARCHAR(50) NOT NULL,
    fecha_pago DATETIME,
    monto DECIMAL(10,2) NOT NULL,
    estado_pago VARCHAR(25) DEFAULT 'Pendiente',
    referencia_transaccion VARCHAR(100),
    id_pedido INT NOT NULL,
    FOREIGN KEY (id_pedido) REFERENCES PEDIDO(id_pedido)
);

-- TABLA ENVIO
CREATE TABLE ENVIO(
    id_envio INT AUTO_INCREMENT PRIMARY KEY,
    fecha_envio DATETIME,
    fecha_entrega DATETIME,
    empresa_transporte VARCHAR(100),
    numero_seguimiento VARCHAR(100),
    estado_envio VARCHAR(25) DEFAULT 'Pendiente',
    id_pedido INT NOT NULL,
    FOREIGN KEY (id_pedido) REFERENCES PEDIDO(id_pedido),
    id_direccion INT NOT NULL,
    FOREIGN KEY (id_direccion) REFERENCES DIRECCION(id_direccion)
);

-- TABLA PEDIDODETALLE
CREATE TABLE PEDIDODETALLE(
    id_detalle_pedido INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    talla VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_pedido) REFERENCES PEDIDO(id_pedido),
    FOREIGN KEY (id_producto) REFERENCES PRODUCTO(id_producto)
);

-- =====================================================
-- DATOS INICIALES: usuarios de prueba
-- ADMIN   admin@somos3.com   / Admin123*
-- CLIENTE cliente@somos3.com / Cliente123*
-- =====================================================
INSERT INTO USUARIO (nombre, correo, contrasena, rol, estado) VALUES
('Administrador Somos3', 'admin@somos3.com', '$2a$10$yYCtdpA214lQOMb1UURo7.w3vk7ccveDJwCZAScOdc2Z7by/bx7gS', 'ADMIN', TRUE),
('Cliente de Prueba', 'cliente@somos3.com', '$2a$10$m1FyMMR2lItRIGh97hR5CeS22qkZqJj6mPeYXbwICkYP9/jM6mUH6', 'CLIENTE', TRUE);

-- =====================================================
-- DATOS INICIALES: catalogo (categorias, productos y tallas)
-- =====================================================

INSERT INTO CATEGORIA (nombre, ruta_imagen, estado) VALUES
('Body', '/img/categorias/body.jpg', TRUE),
('Camisas', '/img/categorias/camisa.jpg', TRUE),
('Jeans', '/img/categorias/jean.jpg', TRUE),
('Tops', '/img/categorias/top.jpg', TRUE);

INSERT INTO PRODUCTO (nombre, precio, ruta_imagen, estado, id_categoria) VALUES
('Body Lila', 4200, '/img/bodys/body-01.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Celeste', 4200, '/img/bodys/body-02.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Rojo', 4200, '/img/bodys/body-03.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Rojo', 4200, '/img/bodys/body-04.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Negro', 4200, '/img/bodys/body-05.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Rosa', 4200, '/img/bodys/body-06.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Vino', 6000, '/img/bodys/body-07.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Verde', 4200, '/img/bodys/body-08.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Lila', 4200, '/img/bodys/body-09.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Nose', 6000, '/img/bodys/body-10.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Amarillo', 6000, '/img/bodys/body-11.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Blanco Manga Corta', 4200, '/img/bodys/body-12.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Blanco', 4200, '/img/bodys/body-13.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Rojo', 4200, '/img/bodys/body-14.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Blanco', 4200, '/img/bodys/body-15.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Body Rosa Palo', 4200, '/img/bodys/body-16.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Body')),
('Camisa Brasil', 10000, '/img/camisas/camisa-01.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Camisas')),
('Camisa Colombia Roja', 10000, '/img/camisas/camisa-02.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Camisas')),
('Camisa Colombia Amarilla', 10000, '/img/camisas/camisa-03.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Camisas')),
('Camisa Colombia Azul', 10000, '/img/camisas/camisa-04.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Camisas')),
('Camisa Colombia Amarilla', 10000, '/img/camisas/camisa-05.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Camisas')),
('Jean Skinny', 25500, '/img/jeans/jean-01.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Ballon', 27500, '/img/jeans/jean-02.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Wide Leg', 27500, '/img/jeans/jean-03.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Wide Leg Licrado', 27500, '/img/jeans/jean-04.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Ballon', 27500, '/img/jeans/jean-05.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Wide Leg Beige Rigido', 29000, '/img/jeans/jean-06.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Skinny', 27500, '/img/jeans/jean-07.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Skinny', 25500, '/img/jeans/jean-08.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Ballon', 25500, '/img/jeans/jean-09.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Wide Leg Blanco', 27500, '/img/jeans/jean-10.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Ballon', 27500, '/img/jeans/jean-11.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Ballon', 27500, '/img/jeans/jean-12.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Jean Ballon', 27500, '/img/jeans/jean-13.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Wide Leg Rigido', 27500, '/img/jeans/jean-14.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Wide Leg Rigido Celeste', 27500, '/img/jeans/jean-15.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Jeans')),
('Crop Top Blanco', 4200, '/img/tops/top-01.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Tops')),
('Crop Top Color Café', 4200, '/img/tops/top-02.jpg', TRUE, (SELECT id_categoria FROM CATEGORIA WHERE nombre = 'Tops'));


-- Tallas y existencias de ejemplo por categoría (el admin las edita por producto)
INSERT INTO PRODUCTO_TALLA (id_producto, talla, existencias)
SELECT p.id_producto, t.talla, t.cant
FROM PRODUCTO p
JOIN CATEGORIA c ON c.id_categoria = p.id_categoria
JOIN (SELECT 'Body' cat, 'S' talla, 5 cant UNION ALL SELECT 'Body', 'M', 5
      UNION ALL SELECT 'Camisas', 'S', 5 UNION ALL SELECT 'Camisas', 'M', 5
      UNION ALL SELECT 'Tops', 'S', 5 UNION ALL SELECT 'Tops', 'M', 5
      UNION ALL SELECT 'Jeans', '8', 3 UNION ALL SELECT 'Jeans', '10', 4 UNION ALL SELECT 'Jeans', '12', 3) t
  ON t.cat = c.nombre;

-- Ofertas y etiquetas de ejemplo para la pantalla principal (el admin las cambia desde Productos)
UPDATE PRODUCTO SET precio_oferta = 3500
WHERE id_producto > 0 AND ruta_imagen IN ('/img/bodys/body-01.jpg', '/img/bodys/body-02.jpg', '/img/bodys/body-03.jpg');
UPDATE PRODUCTO SET precio_oferta = 22000
WHERE id_producto > 0 AND ruta_imagen IN ('/img/jeans/jean-02.jpg', '/img/jeans/jean-03.jpg');
UPDATE PRODUCTO SET etiqueta = 'NUEVO'
WHERE id_producto > 0 AND ruta_imagen IN ('/img/tops/top-01.jpg', '/img/tops/top-02.jpg', '/img/bodys/body-07.jpg', '/img/bodys/body-10.jpg');
UPDATE PRODUCTO SET etiqueta = 'TEMPORADA'
WHERE id_producto > 0 AND ruta_imagen LIKE '/img/camisas/%';

SELECT id_usuario, nombre, correo, rol, estado FROM USUARIO;
DESCRIBE USUARIO;