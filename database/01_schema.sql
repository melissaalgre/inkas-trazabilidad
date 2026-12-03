-- =====================================================================
--  Inka's Berries - Sistema de Gestión y Trazabilidad de Lotes
--  Script 01: Esquema físico (MySQL 8.0+)
--  Basado en el Diseño Lógico/Físico del Avance 2 (sección 3.3).
--  El esquema está COMPLETO (100 %); en este avance se usan desde la
--  aplicación: rol, usuario, fundo, campo, variedad, campana, lote,
--  cosecha, historial_estado y auditoria.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS inkas_trazabilidad;
CREATE DATABASE inkas_trazabilidad
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE inkas_trazabilidad;

-- ---------------------------------------------------------------------
--  Seguridad y acceso
-- ---------------------------------------------------------------------
CREATE TABLE rol (
    id_rol       INT          NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(30)  NOT NULL,
    descripcion  VARCHAR(150) NULL,
    CONSTRAINT pk_rol PRIMARY KEY (id_rol),
    CONSTRAINT uq_rol_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE usuario (
    id_usuario     INT          NOT NULL AUTO_INCREMENT,
    id_rol         INT          NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    correo         VARCHAR(120) NOT NULL,
    password_hash  CHAR(60)     NOT NULL COMMENT 'Hash BCrypt; nunca texto plano (RNF-02)',
    estado         ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ultimo_acceso  DATETIME     NULL,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Maestros / catálogos
-- ---------------------------------------------------------------------
CREATE TABLE fundo (
    id_fundo   INT          NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(80)  NOT NULL,
    ubicacion  VARCHAR(120) NULL,
    estado     ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_fundo PRIMARY KEY (id_fundo),
    CONSTRAINT uq_fundo_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE campo (
    id_campo  INT          NOT NULL AUTO_INCREMENT,
    id_fundo  INT          NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    area_ha   DECIMAL(8,2) NOT NULL,
    estado    ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_campo PRIMARY KEY (id_campo),
    CONSTRAINT uq_campo_fundo_nombre UNIQUE (id_fundo, nombre),
    CONSTRAINT fk_campo_fundo FOREIGN KEY (id_fundo) REFERENCES fundo (id_fundo),
    CONSTRAINT ck_campo_area CHECK (area_ha > 0)
) ENGINE = InnoDB;

CREATE TABLE variedad (
    id_variedad INT          NOT NULL AUTO_INCREMENT,
    nombre      VARCHAR(60)  NOT NULL,
    descripcion VARCHAR(200) NULL,
    estado      ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_variedad PRIMARY KEY (id_variedad),
    CONSTRAINT uq_variedad_nombre UNIQUE (nombre)
) ENGINE = InnoDB;

CREATE TABLE campana (
    id_campana   INT         NOT NULL AUTO_INCREMENT,
    nombre       VARCHAR(40) NOT NULL,
    fecha_inicio DATE        NOT NULL,
    fecha_fin    DATE        NOT NULL,
    estado       ENUM('ACTIVO','INACTIVO') NOT NULL DEFAULT 'ACTIVO',
    CONSTRAINT pk_campana PRIMARY KEY (id_campana),
    CONSTRAINT uq_campana_nombre UNIQUE (nombre),
    CONSTRAINT ck_campana_fechas CHECK (fecha_fin >= fecha_inicio)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Entidad central de trazabilidad
-- ---------------------------------------------------------------------
CREATE TABLE lote (
    id_lote        INT          NOT NULL AUTO_INCREMENT,
    codigo         VARCHAR(20)  NOT NULL,
    id_campo       INT          NOT NULL,
    id_variedad    INT          NOT NULL,
    id_campana     INT          NOT NULL,
    id_responsable INT          NOT NULL,
    estado         ENUM('REGISTRADO','EN_COSECHA','RECIBIDO','EN_CALIDAD',
                        'APROBADO','OBSERVADO','RECHAZADO','EMPACADO')
                   NOT NULL DEFAULT 'REGISTRADO',
    fecha_creacion DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observaciones  VARCHAR(500) NULL,
    CONSTRAINT pk_lote PRIMARY KEY (id_lote),
    CONSTRAINT uq_lote_codigo UNIQUE (codigo),
    CONSTRAINT fk_lote_campo       FOREIGN KEY (id_campo)       REFERENCES campo (id_campo),
    CONSTRAINT fk_lote_variedad    FOREIGN KEY (id_variedad)    REFERENCES variedad (id_variedad),
    CONSTRAINT fk_lote_campana     FOREIGN KEY (id_campana)     REFERENCES campana (id_campana),
    CONSTRAINT fk_lote_responsable FOREIGN KEY (id_responsable) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB;

CREATE INDEX ix_lote_estado         ON lote (estado);
CREATE INDEX ix_lote_fecha_creacion ON lote (fecha_creacion);

-- ---------------------------------------------------------------------
--  Etapas del proceso
-- ---------------------------------------------------------------------
CREATE TABLE cosecha (
    id_cosecha     INT           NOT NULL AUTO_INCREMENT,
    id_lote        INT           NOT NULL,
    id_usuario     INT           NOT NULL,
    fecha          DATE          NOT NULL,
    turno          ENUM('MANANA','TARDE','NOCHE') NOT NULL,
    kg_cosechados  DECIMAL(10,2) NOT NULL,
    observaciones  VARCHAR(500)  NULL,
    fecha_registro DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_cosecha PRIMARY KEY (id_cosecha),
    CONSTRAINT fk_cosecha_lote    FOREIGN KEY (id_lote)    REFERENCES lote (id_lote),
    CONSTRAINT fk_cosecha_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT ck_cosecha_kg CHECK (kg_cosechados > 0)
) ENGINE = InnoDB;

CREATE INDEX ix_cosecha_fecha ON cosecha (fecha);

CREATE TABLE recepcion (
    id_recepcion  INT           NOT NULL AUTO_INCREMENT,
    id_lote       INT           NOT NULL,
    id_usuario    INT           NOT NULL,
    fecha_hora    DATETIME      NOT NULL,
    kg_recibidos  DECIMAL(10,2) NOT NULL,
    condicion     ENUM('BUENA','REGULAR','MALA') NOT NULL,
    observaciones VARCHAR(500)  NULL,
    CONSTRAINT pk_recepcion PRIMARY KEY (id_recepcion),
    CONSTRAINT fk_recepcion_lote    FOREIGN KEY (id_lote)    REFERENCES lote (id_lote),
    CONSTRAINT fk_recepcion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT ck_recepcion_kg CHECK (kg_recibidos > 0)
) ENGINE = InnoDB;

CREATE TABLE control_calidad (
    id_calidad         INT           NOT NULL AUTO_INCREMENT,
    id_lote            INT           NOT NULL,
    id_usuario         INT           NOT NULL,
    fecha_control      DATETIME      NOT NULL,
    resultado          ENUM('APROBADO','OBSERVADO','RECHAZADO') NOT NULL,
    kg_aprobados       DECIMAL(10,2) NOT NULL DEFAULT 0,
    kg_observados      DECIMAL(10,2) NOT NULL DEFAULT 0,
    kg_rechazados      DECIMAL(10,2) NOT NULL DEFAULT 0,
    porcentaje_calidad DECIMAL(5,2)  NULL,
    observaciones      VARCHAR(500)  NULL,
    CONSTRAINT pk_control_calidad PRIMARY KEY (id_calidad),
    CONSTRAINT fk_calidad_lote    FOREIGN KEY (id_lote)    REFERENCES lote (id_lote),
    CONSTRAINT fk_calidad_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT ck_calidad_kg CHECK (kg_aprobados >= 0 AND kg_observados >= 0 AND kg_rechazados >= 0),
    CONSTRAINT ck_calidad_pct CHECK (porcentaje_calidad IS NULL OR porcentaje_calidad BETWEEN 0 AND 100)
) ENGINE = InnoDB;

CREATE TABLE packing (
    id_packing    INT           NOT NULL AUTO_INCREMENT,
    id_lote       INT           NOT NULL,
    id_usuario    INT           NOT NULL,
    fecha         DATE          NOT NULL,
    kg_procesados DECIMAL(10,2) NOT NULL,
    kg_empacados  DECIMAL(10,2) NOT NULL,
    presentacion  VARCHAR(60)   NOT NULL,
    observaciones VARCHAR(500)  NULL,
    CONSTRAINT pk_packing PRIMARY KEY (id_packing),
    CONSTRAINT fk_packing_lote    FOREIGN KEY (id_lote)    REFERENCES lote (id_lote),
    CONSTRAINT fk_packing_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario),
    CONSTRAINT ck_packing_kg CHECK (kg_procesados > 0 AND kg_empacados > 0 AND kg_empacados <= kg_procesados)
) ENGINE = InnoDB;

-- ---------------------------------------------------------------------
--  Trazabilidad y auditoría
-- ---------------------------------------------------------------------
CREATE TABLE historial_estado (
    id_historial    INT          NOT NULL AUTO_INCREMENT,
    id_lote         INT          NOT NULL,
    id_usuario      INT          NOT NULL,
    estado_anterior ENUM('REGISTRADO','EN_COSECHA','RECIBIDO','EN_CALIDAD',
                         'APROBADO','OBSERVADO','RECHAZADO','EMPACADO') NULL,
    estado_nuevo    ENUM('REGISTRADO','EN_COSECHA','RECIBIDO','EN_CALIDAD',
                         'APROBADO','OBSERVADO','RECHAZADO','EMPACADO') NOT NULL,
    fecha_hora      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion     VARCHAR(300) NULL,
    CONSTRAINT pk_historial_estado PRIMARY KEY (id_historial),
    CONSTRAINT fk_historial_lote    FOREIGN KEY (id_lote)    REFERENCES lote (id_lote),
    CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB;

CREATE INDEX ix_historial_fecha ON historial_estado (fecha_hora);

CREATE TABLE auditoria (
    id_auditoria INT          NOT NULL AUTO_INCREMENT,
    id_usuario   INT          NULL COMMENT 'NULL en intentos de login con usuario inexistente',
    fecha_hora   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    accion       VARCHAR(30)  NOT NULL,
    entidad      VARCHAR(40)  NOT NULL,
    registro_id  INT          NULL,
    detalle      VARCHAR(500) NULL,
    ip           VARCHAR(45)  NULL,
    CONSTRAINT pk_auditoria PRIMARY KEY (id_auditoria),
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB;

CREATE INDEX ix_auditoria_fecha ON auditoria (fecha_hora);
