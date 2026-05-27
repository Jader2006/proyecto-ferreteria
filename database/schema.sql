DROP TABLE IF EXISTS alertas CASCADE;
DROP TABLE IF EXISTS movimientos CASCADE;
DROP TABLE IF EXISTS producto_proveedor CASCADE;
DROP TABLE IF EXISTS productos CASCADE;
DROP TABLE IF EXISTS proveedores CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

-- =========================================
-- TABLAS
-- =========================================

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    CONSTRAINT ck_usuario_role
        CHECK (role IN ('ADMIN', 'COMPRAS', 'VENDEDOR', 'CONTADOR'))
);

CREATE TABLE proveedores (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    nit VARCHAR(50) UNIQUE,
    telefono VARCHAR(30),
    email VARCHAR(120),
    direccion VARCHAR(250),
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP
);

CREATE TABLE productos (
    id BIGSERIAL PRIMARY KEY,
    codigo VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    descripcion VARCHAR(500),
    categoria VARCHAR(100) NOT NULL,
    precio_venta NUMERIC(14,2) NOT NULL,
    stock_actual INTEGER NOT NULL DEFAULT 0,
    stock_minimo INTEGER NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP
);

CREATE TABLE producto_proveedor (
    id BIGSERIAL PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    proveedor_id BIGINT NOT NULL,
    precio_compra NUMERIC(14,2) NOT NULL,
    tiempo_entrega_dias INTEGER NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_actualizacion TIMESTAMP,
    CONSTRAINT fk_producto_proveedor_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_producto_proveedor_proveedor
        FOREIGN KEY (proveedor_id)
        REFERENCES proveedores(id)
        ON DELETE CASCADE,
    CONSTRAINT uk_producto_proveedor
        UNIQUE(producto_id, proveedor_id)
);

CREATE TABLE movimientos (
    id BIGSERIAL PRIMARY KEY,
    tipo VARCHAR(20) NOT NULL,
    producto_id BIGINT NOT NULL,
    proveedor_id BIGINT,
    usuario_id BIGINT,
    cantidad INTEGER NOT NULL,
    stock_anterior INTEGER NOT NULL,
    stock_nuevo INTEGER NOT NULL,
    precio_unitario NUMERIC(14,2) NOT NULL,
    total NUMERIC(14,2) NOT NULL,
    observacion VARCHAR(500),
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_movimiento_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos(id),
    CONSTRAINT fk_movimiento_proveedor
        FOREIGN KEY (proveedor_id)
        REFERENCES proveedores(id),
    CONSTRAINT fk_movimiento_usuario
        FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id),
    CONSTRAINT ck_movimiento_tipo
        CHECK (tipo IN ('COMPRA', 'VENTA', 'AJUSTE'))
);

CREATE TABLE alertas (
    id BIGSERIAL PRIMARY KEY,
    producto_id BIGINT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    mensaje VARCHAR(500) NOT NULL,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_atencion TIMESTAMP,
    CONSTRAINT fk_alerta_producto
        FOREIGN KEY (producto_id)
        REFERENCES productos(id)
        ON DELETE CASCADE,
    CONSTRAINT ck_alerta_tipo
        CHECK (tipo IN ('STOCK_BAJO', 'SIN_STOCK')),
    CONSTRAINT ck_alerta_estado
        CHECK (estado IN ('PENDIENTE', 'ATENDIDA'))
);

-- =========================================
-- INDICES
-- =========================================

CREATE INDEX idx_producto_codigo ON productos(codigo);
CREATE INDEX idx_producto_nombre ON productos(nombre);
CREATE INDEX idx_movimiento_fecha ON movimientos(fecha);
CREATE INDEX idx_alerta_estado ON alertas(estado);

-- El esquema no inserta datos de ejemplo.
-- Toda la informacion operativa debe cargarse desde la base de datos mediante la API
-- o mediante scripts propios del ambiente.
