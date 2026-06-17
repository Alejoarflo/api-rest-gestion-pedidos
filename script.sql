-- ============================================================
--  Script de base de datos - API de Gestion de Pedidos
-- ============================================================
-- 1. Crear la base de datos (ejecutar conectado a 'postgres').
CREATE DATABASE db_pedidos;

-- 2. Las tablas (clientes, productos, pedidos, detalle_pedidos) se generan
--    automaticamente por Hibernate gracias a:
--    spring.jpa.hibernate.ddl-auto=update
--
--    No es necesario crear las tablas manualmente. Si se desea el DDL
--    explicito, este es el modelo equivalente que genera Hibernate:

-- CREATE TABLE clientes (
--     id            BIGSERIAL PRIMARY KEY,
--     nombre        VARCHAR(255) NOT NULL,
--     apellido      VARCHAR(255) NOT NULL,
--     dni           VARCHAR(8)   NOT NULL UNIQUE,
--     correo        VARCHAR(255) NOT NULL UNIQUE,
--     fecha_registro TIMESTAMP   NOT NULL
-- );

-- CREATE TABLE productos (
--     id          BIGSERIAL PRIMARY KEY,
--     nombre      VARCHAR(255)   NOT NULL,
--     descripcion VARCHAR(255),
--     precio      NUMERIC(12,2)  NOT NULL,
--     stock       INTEGER        NOT NULL,
--     estado      BOOLEAN        NOT NULL
-- );

-- CREATE TABLE pedidos (
--     id           BIGSERIAL PRIMARY KEY,
--     fecha_pedido TIMESTAMP     NOT NULL,
--     estado       VARCHAR(255)  NOT NULL,
--     total        NUMERIC(12,2) NOT NULL,
--     cliente_id   BIGINT        NOT NULL REFERENCES clientes(id)
-- );

-- CREATE TABLE detalle_pedidos (
--     id              BIGSERIAL PRIMARY KEY,
--     producto_id     BIGINT        NOT NULL,
--     nombre_producto VARCHAR(255)  NOT NULL,
--     cantidad        INTEGER       NOT NULL,
--     precio_unitario NUMERIC(12,2) NOT NULL,
--     subtotal        NUMERIC(12,2) NOT NULL,
--     pedido_id       BIGINT        NOT NULL REFERENCES pedidos(id)
-- );

-- 3. (Opcional) Datos de ejemplo para probar rapido:
-- INSERT INTO productos (nombre, descripcion, precio, stock, estado)
-- VALUES ('Teclado mecanico', 'Teclado RGB', 150.00, 20, true),
--        ('Mouse gamer', 'Mouse optico', 80.00, 15, true);
