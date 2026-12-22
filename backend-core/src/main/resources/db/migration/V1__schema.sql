-- Esquema inicial de PayFlow Ledger
CREATE TABLE IF NOT EXISTS cuentas (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(50) UNIQUE NOT NULL,
    titular VARCHAR(150) NOT NULL,
    saldo_disponible NUMERIC(19,2) NOT NULL DEFAULT 0,
    moneda VARCHAR(3) NOT NULL DEFAULT 'USD',
    version BIGINT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS movimientos_ledger (
    id BIGSERIAL PRIMARY KEY,
    cuenta_id BIGINT NOT NULL REFERENCES cuentas(id),
    tipo VARCHAR(20) NOT NULL,
    monto NUMERIC(19,2) NOT NULL,
    descripcion VARCHAR(500),
    referencia_externa VARCHAR(100),
    saldo_anterior NUMERIC(19,2),
    saldo_nuevo NUMERIC(19,2),
    fecha_operacion TIMESTAMP,
    created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS facturas (
    id BIGSERIAL PRIMARY KEY,
    numero_factura VARCHAR(50) UNIQUE NOT NULL,
    cliente_id VARCHAR(100) NOT NULL,
    cliente_nombre VARCHAR(200) NOT NULL,
    monto NUMERIC(19,2) NOT NULL,
    moneda VARCHAR(3) NOT NULL DEFAULT 'USD',
    estado VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
    fecha_emision TIMESTAMP,
    fecha_vencimiento TIMESTAMP,
    fecha_pago TIMESTAMP,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS webhooks_entregados (
    id BIGSERIAL PRIMARY KEY,
    webhook_id VARCHAR(100) UNIQUE NOT NULL,
    evento VARCHAR(100) NOT NULL,
    payload_hash VARCHAR(64),
    firma_hmac VARCHAR(128),
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    intentos INT NOT NULL DEFAULT 0,
    ultimo_intento TIMESTAMP,
    respuesta TEXT,
    error TEXT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS usuarios (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP
);

CREATE TABLE IF NOT EXISTS idempotency_keys (
    key_value VARCHAR(255) PRIMARY KEY,
    creado_en TIMESTAMP,
    procesado_en TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_movimientos_cuenta ON movimientos_ledger(cuenta_id);
CREATE INDEX IF NOT EXISTS idx_webhooks_estado ON webhooks_entregados(estado);
CREATE INDEX IF NOT EXISTS idx_facturas_estado ON facturas(estado);
