-- =========================================================
-- Sistema de Reservas — Barberías/Peluquerías
-- =========================================================

-- Extensión necesaria para el EXCLUDE constraint anti-doble-booking
CREATE
EXTENSION IF NOT EXISTS btree_gist;

-- ---------------------------------------------------------
-- Tipos ENUM
-- ---------------------------------------------------------
CREATE TYPE dia_semana_enum AS ENUM ('LUN','MAR','MIE','JUE','VIE','SAB','DOM');
CREATE TYPE estado_reserva_enum AS ENUM ('PENDIENTE','CONFIRMADA','CANCELADA','COMPLETADA');
CREATE TYPE canal_origen_enum AS ENUM ('WEB','WHATSAPP','MANUAL');

-- ---------------------------------------------------------
-- 1. Negocio (barbería)
-- ---------------------------------------------------------
CREATE TABLE business
(
    id                BIGSERIAL PRIMARY KEY,
    nombre            VARCHAR(150) NOT NULL,
    telefono_whatsapp VARCHAR(20)  NOT NULL,
    direccion         VARCHAR(255),
    zona_horaria      VARCHAR(50)  NOT NULL DEFAULT 'America/Lima',
    activo            BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------------------------------
-- 2. Profesional (barbero)
-- ---------------------------------------------------------
CREATE TABLE professional
(
    id             BIGSERIAL PRIMARY KEY,
    business_id    BIGINT       NOT NULL REFERENCES business (id) ON DELETE CASCADE,
    nombre         VARCHAR(150) NOT NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_professional_business ON professional (business_id);

-- ---------------------------------------------------------
-- 3. Servicio (corte, barba, etc.)
-- ---------------------------------------------------------
CREATE TABLE service
(
    id               BIGSERIAL PRIMARY KEY,
    business_id      BIGINT         NOT NULL REFERENCES business (id) ON DELETE CASCADE,
    nombre           VARCHAR(150)   NOT NULL,
    duracion_minutos INTEGER        NOT NULL CHECK (duracion_minutos > 0),
    precio           NUMERIC(10, 2) NOT NULL,
    activo           BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_service_business ON service (business_id);

-- ---------------------------------------------------------
-- 4. Relación N:M entre profesional y servicio
-- ---------------------------------------------------------
CREATE TABLE professional_service
(
    professional_id BIGINT NOT NULL REFERENCES professional (id) ON DELETE CASCADE,
    service_id      BIGINT NOT NULL REFERENCES service (id) ON DELETE CASCADE,
    PRIMARY KEY (professional_id, service_id)
);

-- ---------------------------------------------------------
-- 5. Horario de trabajo recurrente (semanal)
-- ---------------------------------------------------------
CREATE TABLE work_schedule
(
    id              BIGSERIAL PRIMARY KEY,
    professional_id BIGINT          NOT NULL REFERENCES professional (id) ON DELETE CASCADE,
    dia_semana      dia_semana_enum NOT NULL,
    hora_inicio     TIME            NOT NULL,
    hora_fin        TIME            NOT NULL,
    CHECK (hora_fin > hora_inicio)
);

CREATE INDEX idx_ws_professional_dia ON work_schedule (professional_id, dia_semana);

-- ---------------------------------------------------------
-- 6. Excepciones puntuales (feriado, día libre, horario especial)
-- ---------------------------------------------------------
CREATE TABLE schedule_exception
(
    id                 BIGSERIAL PRIMARY KEY,
    professional_id    BIGINT  NOT NULL REFERENCES professional (id) ON DELETE CASCADE,
    fecha              DATE    NOT NULL,
    disponible         BOOLEAN NOT NULL DEFAULT FALSE,
    hora_inicio_custom TIME NULL,
    hora_fin_custom    TIME NULL,
    UNIQUE (professional_id, fecha)
);

-- ---------------------------------------------------------
-- 7. Cliente final
-- ---------------------------------------------------------
CREATE TABLE client
(
    id             BIGSERIAL PRIMARY KEY,
    business_id    BIGINT       NOT NULL REFERENCES business (id) ON DELETE CASCADE,
    nombre         VARCHAR(150) NOT NULL,
    telefono       VARCHAR(20)  NOT NULL,
    fecha_creacion TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (business_id, telefono)
);

-- ---------------------------------------------------------
-- 8. Reserva
-- ---------------------------------------------------------
CREATE TABLE booking
(
    id                BIGSERIAL PRIMARY KEY,
    business_id       BIGINT              NOT NULL REFERENCES business (id),
    service_id        BIGINT              NOT NULL REFERENCES service (id),
    professional_id   BIGINT              NOT NULL REFERENCES professional (id),
    client_id         BIGINT              NOT NULL REFERENCES client (id),
    fecha_hora_inicio TIMESTAMP           NOT NULL,
    fecha_hora_fin    TIMESTAMP           NOT NULL,
    estado            estado_reserva_enum NOT NULL DEFAULT 'PENDIENTE',
    canal_origen      canal_origen_enum   NOT NULL,
    fecha_creacion    TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (fecha_hora_fin > fecha_hora_inicio),

    CONSTRAINT        no_overlap_professional EXCLUDE USING gist (
            professional_id WITH =,
            tsrange(fecha_hora_inicio, fecha_hora_fin) WITH &&
        ) WHERE (estado <> 'CANCELADA')
);

CREATE INDEX idx_booking_professional_fecha ON booking (professional_id, fecha_hora_inicio, fecha_hora_fin);
CREATE INDEX idx_booking_business_fecha ON booking (business_id, fecha_hora_inicio);