CREATE DATABASE IF NOT EXISTS faunaria
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE faunaria;
DROP TABLE IF EXISTS mascota;

-- Propietario (rut normalizado: sin puntos y con guion, ej: 12345678-5)
CREATE TABLE IF NOT EXISTS propietario (
                                           rut             VARCHAR(10)  NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono        CHAR(9)      NOT NULL,
    PRIMARY KEY (rut),
    CONSTRAINT chk_prop_nombre   CHECK (CHAR_LENGTH(TRIM(nombre_completo)) > 0),
    CONSTRAINT chk_prop_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    );

-- Mascota (tabla única para perro, gato y ave)
CREATE TABLE IF NOT EXISTS mascota (
                                       codigo          CHAR(8)       NOT NULL,
    nombre          VARCHAR(50)   NOT NULL,
    edad            TINYINT UNSIGNED NOT NULL,
    peso            DECIMAL(5,2)  NOT NULL,
    sexo            VARCHAR(6)    NOT NULL,
    estado          VARCHAR(12)   NOT NULL DEFAULT 'REGISTRADA',
    tipo            VARCHAR(5)    NOT NULL,
    rut_propietario VARCHAR(10)   NOT NULL,

    -- Propios del perro
    raza            VARCHAR(20)   NULL,
    tamanio          VARCHAR(10)   NULL,
    -- Propios del gato
    color_pelaje    VARCHAR(10)   NULL,
    entorno         VARCHAR(10)   NULL,
    -- Propios del ave
    especie_ave     VARCHAR(15)   NULL,
    envergadura     SMALLINT UNSIGNED NULL,

    PRIMARY KEY (codigo),

    CONSTRAINT fk_mascota_propietario
    FOREIGN KEY (rut_propietario) REFERENCES propietario (rut)
    ON UPDATE CASCADE
    ON DELETE RESTRICT,

    CONSTRAINT chk_masc_codigo CHECK (codigo REGEXP '^FAU-[0-9]{4}$'),
    CONSTRAINT chk_masc_nombre CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_masc_edad   CHECK (edad BETWEEN 0 AND 20),
    CONSTRAINT chk_masc_peso   CHECK (peso > 0 AND peso <= 30),
    CONSTRAINT chk_masc_sexo   CHECK (sexo IN ('Macho', 'Hembra')),
    CONSTRAINT chk_masc_estado CHECK (estado IN ('REGISTRADA', 'EN_ATENCION', 'ATENDIDA')),
    CONSTRAINT chk_masc_tipo   CHECK (tipo IN ('PERRO', 'GATO', 'AVE')),

    CONSTRAINT chk_masc_perro CHECK (
                                        tipo <> 'PERRO' OR (raza IS NOT NULL AND tamanio IS NOT NULL
                                        AND color_pelaje IS NULL AND entorno IS NULL
                                        AND especie_ave IS NULL AND envergadura IS NULL)),
    CONSTRAINT chk_masc_gato CHECK (
                                       tipo <> 'GATO' OR (color_pelaje IS NOT NULL AND entorno IS NOT NULL
                                       AND raza IS NULL AND tamanio IS NULL
                                       AND especie_ave IS NULL AND envergadura IS NULL)),
    CONSTRAINT chk_masc_ave CHECK (
                                      tipo <> 'AVE' OR (especie_ave IS NOT NULL AND envergadura BETWEEN 2 AND 100
                                      AND raza IS NULL AND tamanio IS NULL
                                      AND color_pelaje IS NULL AND entorno IS NULL))
    );

CREATE INDEX idx_mascota_tipo_estado ON mascota (tipo, estado);