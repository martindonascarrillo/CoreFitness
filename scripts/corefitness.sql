CREATE DATABASE IF NOT EXISTS corefitness
CHARACTER SET utf8mb4
COLLATE utf8mb4_spanish_ci;

USE corefitness;

SELECT DATABASE(), @@port, VERSION();

CREATE TABLE IF NOT EXISTS socio (
    codigo CHAR(5) PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS membresia (
    codigo CHAR(7) PRIMARY KEY,
    nombre_plan VARCHAR(60) NOT NULL,
    codigo_socio CHAR(5) NOT NULL,
    duracion_meses INT NOT NULL,
    estado VARCHAR(12) NOT NULL DEFAULT 'INSCRITA',
    tipo VARCHAR(10) NOT NULL,

    franja_acceso VARCHAR(8) NULL,
    asesoria_inicial BOOLEAN NULL,

    clases_por_semana INT NULL,
    actividad VARCHAR(10) NULL,

    CONSTRAINT fk_membresia_socio
        FOREIGN KEY (codigo_socio)
        REFERENCES socio(codigo),

    CONSTRAINT ck_duracion
        CHECK (duracion_meses BETWEEN 1 AND 12),

    CONSTRAINT ck_estado
        CHECK (estado IN ('INSCRITA','ACTIVA','FINALIZADA')),

    CONSTRAINT ck_tipo
        CHECK (tipo IN ('SALA','CLASES')),

    CONSTRAINT ck_datos_tipo
        CHECK (
            (tipo = 'SALA'
            AND franja_acceso IS NOT NULL
            AND franja_acceso IN ('REDUCIDA','COMPLETA')
            AND asesoria_inicial IS NOT NULL
            AND asesoria_inicial IN (0,1)
            AND clases_por_semana IS NULL
            AND actividad IS NULL)
            OR
            (tipo = 'CLASES'
            AND clases_por_semana IS NOT NULL
            AND clases_por_semana BETWEEN 1 AND 5
            AND actividad IS NOT NULL
            AND actividad IN ('FUNCIONAL','SPINNING')
            AND franja_acceso IS NULL
            AND asesoria_inicial IS NULL)
        )
) ENGINE=InnoDB;

SHOW TABLES;
