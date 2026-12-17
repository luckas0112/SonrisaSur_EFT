

CREATE DATABASE IF NOT EXISTS sonrisasur
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sonrisasur;


CREATE TABLE IF NOT EXISTS tipo_tratamiento (
    id_tipo INT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(20) NOT NULL UNIQUE
);


CREATE TABLE IF NOT EXISTS estado_tratamiento (
    id_estado INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(20) NOT NULL UNIQUE,
    orden     INT NOT NULL UNIQUE
);


CREATE TABLE IF NOT EXISTS paciente (
    id_paciente     INT AUTO_INCREMENT PRIMARY KEY,
    rut             VARCHAR(10)  NOT NULL UNIQUE,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    CONSTRAINT chk_paciente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);


CREATE TABLE IF NOT EXISTS tratamiento (
    codigo       CHAR(7)      PRIMARY KEY,
    descripcion  VARCHAR(200) NOT NULL,
    pieza_dental INT          NOT NULL,
    duracion_min INT          NOT NULL,
    id_paciente  INT          NOT NULL,
    id_tipo      INT          NOT NULL,
    id_estado    INT          NOT NULL,
    CONSTRAINT chk_tratamiento_codigo   CHECK (codigo REGEXP '^TR-[0-9]{4}$'),
    CONSTRAINT chk_tratamiento_pieza    CHECK (pieza_dental BETWEEN 1 AND 32),
    CONSTRAINT chk_tratamiento_duracion CHECK (duracion_min BETWEEN 15 AND 180),
    CONSTRAINT fk_tratamiento_paciente
        FOREIGN KEY (id_paciente) REFERENCES paciente (id_paciente),
    CONSTRAINT fk_tratamiento_tipo
        FOREIGN KEY (id_tipo) REFERENCES tipo_tratamiento (id_tipo),
    CONSTRAINT fk_tratamiento_estado
        FOREIGN KEY (id_estado) REFERENCES estado_tratamiento (id_estado)
);


CREATE TABLE IF NOT EXISTS ortodoncia (
    codigo       CHAR(7)     PRIMARY KEY,
    tipo_aparato VARCHAR(10) NOT NULL,
    meses        INT         NOT NULL,
    CONSTRAINT chk_ortodoncia_aparato CHECK (tipo_aparato IN ('METALICO', 'ESTETICO', 'ALINEADOR')),
    CONSTRAINT chk_ortodoncia_meses   CHECK (meses BETWEEN 6 AND 36),
    CONSTRAINT fk_ortodoncia_tratamiento
        FOREIGN KEY (codigo) REFERENCES tratamiento (codigo)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS endodoncia (
    codigo      CHAR(7)    PRIMARY KEY,
    conductos   INT        NOT NULL,
    complejidad VARCHAR(5) NOT NULL,
    CONSTRAINT chk_endodoncia_conductos    CHECK (conductos BETWEEN 1 AND 4),
    CONSTRAINT chk_endodoncia_complejidad  CHECK (complejidad IN ('BAJA', 'MEDIA', 'ALTA')),
    CONSTRAINT fk_endodoncia_tratamiento
        FOREIGN KEY (codigo) REFERENCES tratamiento (codigo)
        ON DELETE CASCADE
);


INSERT IGNORE INTO tipo_tratamiento (id_tipo, nombre) VALUES
    (1, 'Ortodoncia'),
    (2, 'Endodoncia');

INSERT IGNORE INTO estado_tratamiento (id_estado, nombre, orden) VALUES
    (1, 'Agendado',   1),
    (2, 'En curso',   2),
    (3, 'Finalizado', 3);
