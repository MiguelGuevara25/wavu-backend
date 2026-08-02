CREATE TABLE usuario
(
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(150) NOT NULL UNIQUE,
    password        VARCHAR(255) NOT NULL,
    rol             VARCHAR(20)  NOT NULL,
    business_id     BIGINT NULL REFERENCES business(id),
    professional_id BIGINT NULL REFERENCES professional(id),
    activo          BOOLEAN      NOT NULL DEFAULT TRUE,
    fecha_creacion  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_usuario_business ON usuario (business_id);