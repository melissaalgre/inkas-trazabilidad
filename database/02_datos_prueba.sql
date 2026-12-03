-- =====================================================================
--  Inka's Berries - Script 02: Datos de prueba (FICTICIOS, RNF-13)
--  Las fechas se calculan respecto a CURDATE() para que el dashboard
--  siempre muestre actividad "de hoy" al momento de la demostración.
--
--  Contraseña de TODOS los usuarios demo:  Inkas2026!
--  (almacenada como hash BCrypt, costo 10)
-- =====================================================================
USE inkas_trazabilidad;

SET NAMES utf8mb4;
SET @d0 = CURDATE();
SET @hash = '$2a$10$LEuGeVDbKAFVeK5aWs8Qt.h5bxaYx3wwISS.JJLlthdl1QUu1def6';

-- ---------------------------------------------------------------- Roles
INSERT INTO rol (id_rol, nombre, descripcion) VALUES
 (1, 'ADMINISTRADOR', 'Administra usuarios, maestros y consulta auditoría'),
 (2, 'SUPERVISOR',    'Consulta dashboard, trazabilidad y reportes'),
 (3, 'COSECHA',       'Crea lotes y registra cosechas'),
 (4, 'RECEPCION',     'Registra la recepción de lotes en planta'),
 (5, 'CALIDAD',       'Registra el control de calidad de los lotes'),
 (6, 'PACKING',       'Registra el procesamiento y empaque');

-- ------------------------------------------------------------- Usuarios
INSERT INTO usuario (id_usuario, id_rol, nombre, correo, password_hash, estado) VALUES
 (1, 1, 'Carlos Mendoza',  'admin@inkasberries.pe',      @hash, 'ACTIVO'),
 (2, 2, 'María Fernández', 'supervisor@inkasberries.pe', @hash, 'ACTIVO'),
 (3, 3, 'Juan Pérez',      'cosecha@inkasberries.pe',    @hash, 'ACTIVO'),
 (4, 4, 'Luis Rojas',      'recepcion@inkasberries.pe',  @hash, 'ACTIVO'),
 (5, 5, 'Rosa Vega',       'calidad@inkasberries.pe',    @hash, 'ACTIVO'),
 (6, 6, 'Pedro León',      'packing@inkasberries.pe',    @hash, 'ACTIVO'),
 (7, 3, 'Ana Torres',      'ana.torres@inkasberries.pe', @hash, 'ACTIVO'),
 (8, 3, 'Usuario Inactivo','inactivo@inkasberries.pe',   @hash, 'INACTIVO');

-- ------------------------------------------------------------ Maestros
INSERT INTO fundo (id_fundo, nombre, ubicacion) VALUES
 (1, 'Fundo Salvador', 'Ica'),
 (2, 'Fundo Norte',    'Huaral, Lima');

INSERT INTO campo (id_campo, id_fundo, nombre, area_ha) VALUES
 (1, 1, 'Campo A1', 12.50),
 (2, 1, 'Campo A2', 10.00),
 (3, 1, 'Campo B1', 15.20),
 (4, 2, 'Campo N1',  8.40),
 (5, 2, 'Campo N2',  9.10);

INSERT INTO variedad (id_variedad, nombre, descripcion) VALUES
 (1, 'Biloxi',     'Variedad de bajo requerimiento de frío'),
 (2, 'Sekoya Pop', 'Fruto de calibre grande y alta firmeza'),
 (3, 'Ventura',    'Alta productividad y buen sabor'),
 (4, 'Emerald',    'Cosecha temprana, fruto grande');

INSERT INTO campana (id_campana, nombre, fecha_inicio, fecha_fin) VALUES
 (1, '2026', '2026-03-01', '2027-02-28');

-- ---------------------------------------------------------------- Lotes
INSERT INTO lote (id_lote, codigo, id_campo, id_variedad, id_campana, id_responsable, estado, fecha_creacion, observaciones) VALUES
 ( 1, 'LO-2026-001', 1, 1, 1, 3, 'EMPACADO',   TIMESTAMP(@d0 - INTERVAL 6 DAY, '07:00:00'), NULL),
 ( 2, 'LO-2026-002', 2, 2, 1, 7, 'EMPACADO',   TIMESTAMP(@d0 - INTERVAL 5 DAY, '07:15:00'), NULL),
 ( 3, 'LO-2026-003', 4, 3, 1, 3, 'APROBADO',   TIMESTAMP(@d0 - INTERVAL 4 DAY, '07:00:00'), NULL),
 ( 4, 'LO-2026-004', 3, 1, 1, 7, 'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 3 DAY, '06:50:00'), NULL),
 ( 5, 'LO-2026-005', 5, 3, 1, 3, 'OBSERVADO',  TIMESTAMP(@d0 - INTERVAL 3 DAY, '07:30:00'), 'Revisar firmeza en próxima evaluación'),
 ( 6, 'LO-2026-006', 1, 2, 1, 7, 'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 2 DAY, '07:00:00'), NULL),
 ( 7, 'LO-2026-007', 4, 4, 1, 3, 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 2 DAY, '06:40:00'), 'Cosecha en dos jornadas'),
 ( 8, 'LO-2026-008', 2, 1, 1, 7, 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 1 DAY, '07:00:00'), NULL),
 ( 9, 'LO-2026-009', 3, 3, 1, 3, 'EN_COSECHA', TIMESTAMP(@d0,                  '06:30:00'), NULL),
 (10, 'LO-2026-010', 5, 2, 1, 7, 'REGISTRADO', TIMESTAMP(@d0,                  '06:00:00'), NULL),
 (11, 'LO-2026-011', 4, 1, 1, 3, 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 1 DAY, '07:00:00'), NULL),
 (12, 'LO-2026-012', 1, 4, 1, 7, 'RECHAZADO',  TIMESTAMP(@d0 - INTERVAL 7 DAY, '06:30:00'), NULL);

-- -------------------------------------------------------------- Cosecha
INSERT INTO cosecha (id_lote, id_usuario, fecha, turno, kg_cosechados, observaciones, fecha_registro) VALUES
 ( 1, 3, @d0 - INTERVAL 6 DAY, 'MANANA', 1850.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 6 DAY, '12:00:00')),
 ( 2, 7, @d0 - INTERVAL 5 DAY, 'MANANA', 2120.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 5 DAY, '12:00:00')),
 ( 3, 3, @d0 - INTERVAL 4 DAY, 'TARDE',  1975.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 4 DAY, '16:00:00')),
 ( 4, 7, @d0 - INTERVAL 3 DAY, 'MANANA', 2340.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 3 DAY, '11:00:00')),
 ( 5, 3, @d0 - INTERVAL 3 DAY, 'TARDE',  1680.00, 'Jornada con llovizna',   TIMESTAMP(@d0 - INTERVAL 3 DAY, '16:30:00')),
 ( 6, 7, @d0 - INTERVAL 2 DAY, 'MANANA', 2010.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 2 DAY, '11:30:00')),
 ( 7, 3, @d0 - INTERVAL 2 DAY, 'MANANA',  900.00, 'Primera pasada',         TIMESTAMP(@d0 - INTERVAL 2 DAY, '11:00:00')),
 ( 7, 3, @d0 - INTERVAL 1 DAY, 'MANANA', 1100.00, 'Segunda pasada',         TIMESTAMP(@d0 - INTERVAL 1 DAY, '11:00:00')),
 ( 8, 7, @d0,                  'MANANA', 1250.00, NULL,                     TIMESTAMP(@d0,                  '06:45:00')),
 ( 9, 3, @d0,                  'MANANA',  980.00, NULL,                     TIMESTAMP(@d0,                  '07:10:00')),
 (11, 3, @d0 - INTERVAL 1 DAY, 'TARDE',  1500.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 1 DAY, '16:00:00')),
 (12, 7, @d0 - INTERVAL 7 DAY, 'MANANA', 1400.00, NULL,                     TIMESTAMP(@d0 - INTERVAL 7 DAY, '11:00:00'));

-- ---------------------------------------- Recepción (módulo del próximo avance)
INSERT INTO recepcion (id_lote, id_usuario, fecha_hora, kg_recibidos, condicion) VALUES
 ( 1, 4, TIMESTAMP(@d0 - INTERVAL 6 DAY, '15:00:00'), 1830.00, 'BUENA'),
 ( 2, 4, TIMESTAMP(@d0 - INTERVAL 5 DAY, '15:30:00'), 2100.00, 'BUENA'),
 ( 3, 4, TIMESTAMP(@d0 - INTERVAL 4 DAY, '18:00:00'), 1950.00, 'BUENA'),
 ( 4, 4, TIMESTAMP(@d0 - INTERVAL 3 DAY, '14:00:00'), 2310.00, 'BUENA'),
 ( 5, 4, TIMESTAMP(@d0 - INTERVAL 3 DAY, '18:30:00'), 1660.00, 'REGULAR'),
 ( 6, 4, TIMESTAMP(@d0 - INTERVAL 2 DAY, '14:00:00'), 1985.00, 'BUENA'),
 (11, 4, TIMESTAMP(@d0,                  '05:30:00'), 1480.00, 'BUENA'),
 (12, 4, TIMESTAMP(@d0 - INTERVAL 7 DAY, '15:00:00'), 1390.00, 'MALA');

-- ---------------------------------- Control de calidad (módulo del próximo avance)
INSERT INTO control_calidad (id_lote, id_usuario, fecha_control, resultado, kg_aprobados, kg_observados, kg_rechazados, porcentaje_calidad, observaciones) VALUES
 ( 1, 5, TIMESTAMP(@d0 - INTERVAL 5 DAY, '09:00:00'), 'APROBADO',  1790.00,  40.00,    0.00, 97.81, NULL),
 ( 2, 5, TIMESTAMP(@d0 - INTERVAL 4 DAY, '09:00:00'), 'APROBADO',  2060.00,  40.00,    0.00, 98.10, NULL),
 ( 3, 5, TIMESTAMP(@d0 - INTERVAL 3 DAY, '10:00:00'), 'APROBADO',  1850.00, 100.00,    0.00, 94.87, NULL),
 ( 5, 5, TIMESTAMP(@d0 - INTERVAL 2 DAY, '10:00:00'), 'OBSERVADO', 1200.00, 430.00,   30.00, 72.29, 'Presencia de fruta blanda en la muestra'),
 (12, 5, TIMESTAMP(@d0 - INTERVAL 6 DAY, '09:00:00'), 'RECHAZADO',    0.00,   0.00, 1390.00,  0.00, 'Daño por hongos sobre el umbral permitido');

-- --------------------------------------------- Packing (módulo del próximo avance)
INSERT INTO packing (id_lote, id_usuario, fecha, kg_procesados, kg_empacados, presentacion) VALUES
 (1, 6, @d0 - INTERVAL 3 DAY, 1790.00, 1720.00, 'Clamshell 125 g'),
 (2, 6, @d0,                  2060.00, 1980.00, 'Clamshell 170 g');

-- -------------------------------------------------- Historial de estados
INSERT INTO historial_estado (id_lote, id_usuario, estado_anterior, estado_nuevo, fecha_hora, observacion) VALUES
 -- LO-2026-001
 ( 1, 3, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 6 DAY, '07:00:00'), 'Lote creado'),
 ( 1, 3, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 6 DAY, '12:00:00'), 'Primera cosecha registrada'),
 ( 1, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 6 DAY, '15:00:00'), 'Ingreso a planta'),
 ( 1, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 5 DAY, '08:00:00'), 'Inicio de evaluación'),
 ( 1, 5, 'EN_CALIDAD', 'APROBADO',   TIMESTAMP(@d0 - INTERVAL 5 DAY, '09:00:00'), 'Calidad 97.81 %'),
 ( 1, 6, 'APROBADO',   'EMPACADO',   TIMESTAMP(@d0 - INTERVAL 3 DAY, '16:00:00'), 'Clamshell 125 g'),
 -- LO-2026-002
 ( 2, 7, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 5 DAY, '07:15:00'), 'Lote creado'),
 ( 2, 7, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 5 DAY, '12:00:00'), 'Primera cosecha registrada'),
 ( 2, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 5 DAY, '15:30:00'), 'Ingreso a planta'),
 ( 2, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 4 DAY, '08:00:00'), 'Inicio de evaluación'),
 ( 2, 5, 'EN_CALIDAD', 'APROBADO',   TIMESTAMP(@d0 - INTERVAL 4 DAY, '09:00:00'), 'Calidad 98.10 %'),
 ( 2, 6, 'APROBADO',   'EMPACADO',   TIMESTAMP(@d0,                  '05:45:00'), 'Clamshell 170 g'),
 -- LO-2026-003
 ( 3, 3, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 4 DAY, '07:00:00'), 'Lote creado'),
 ( 3, 3, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 4 DAY, '16:00:00'), 'Primera cosecha registrada'),
 ( 3, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 4 DAY, '18:00:00'), 'Ingreso a planta'),
 ( 3, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 3 DAY, '08:00:00'), 'Inicio de evaluación'),
 ( 3, 5, 'EN_CALIDAD', 'APROBADO',   TIMESTAMP(@d0 - INTERVAL 3 DAY, '10:00:00'), 'Calidad 94.87 %'),
 -- LO-2026-004
 ( 4, 7, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 3 DAY, '06:50:00'), 'Lote creado'),
 ( 4, 7, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 3 DAY, '11:00:00'), 'Primera cosecha registrada'),
 ( 4, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 3 DAY, '14:00:00'), 'Ingreso a planta'),
 ( 4, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 2 DAY, '08:00:00'), 'Inicio de evaluación'),
 -- LO-2026-005
 ( 5, 3, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 3 DAY, '07:30:00'), 'Lote creado'),
 ( 5, 3, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 3 DAY, '16:30:00'), 'Primera cosecha registrada'),
 ( 5, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 3 DAY, '18:30:00'), 'Ingreso a planta'),
 ( 5, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 2 DAY, '08:30:00'), 'Inicio de evaluación'),
 ( 5, 5, 'EN_CALIDAD', 'OBSERVADO',  TIMESTAMP(@d0 - INTERVAL 2 DAY, '10:00:00'), 'Presencia de fruta blanda en la muestra'),
 -- LO-2026-006
 ( 6, 7, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 2 DAY, '07:00:00'), 'Lote creado'),
 ( 6, 7, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 2 DAY, '11:30:00'), 'Primera cosecha registrada'),
 ( 6, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 2 DAY, '14:00:00'), 'Ingreso a planta'),
 ( 6, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 1 DAY, '08:00:00'), 'Inicio de evaluación'),
 -- LO-2026-007
 ( 7, 3, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 2 DAY, '06:40:00'), 'Lote creado'),
 ( 7, 3, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 2 DAY, '11:00:00'), 'Primera cosecha registrada'),
 -- LO-2026-008
 ( 8, 7, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 1 DAY, '07:00:00'), 'Lote creado'),
 ( 8, 7, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0,                  '06:45:00'), 'Primera cosecha registrada'),
 -- LO-2026-009
 ( 9, 3, NULL,         'REGISTRADO', TIMESTAMP(@d0,                  '06:30:00'), 'Lote creado'),
 ( 9, 3, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0,                  '07:10:00'), 'Primera cosecha registrada'),
 -- LO-2026-010
 (10, 7, NULL,         'REGISTRADO', TIMESTAMP(@d0,                  '06:00:00'), 'Lote creado'),
 -- LO-2026-011
 (11, 3, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 1 DAY, '07:00:00'), 'Lote creado'),
 (11, 3, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 1 DAY, '16:00:00'), 'Primera cosecha registrada'),
 (11, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0,                  '05:30:00'), 'Ingreso a planta'),
 -- LO-2026-012
 (12, 7, NULL,         'REGISTRADO', TIMESTAMP(@d0 - INTERVAL 7 DAY, '06:30:00'), 'Lote creado'),
 (12, 7, 'REGISTRADO', 'EN_COSECHA', TIMESTAMP(@d0 - INTERVAL 7 DAY, '11:00:00'), 'Primera cosecha registrada'),
 (12, 4, 'EN_COSECHA', 'RECIBIDO',   TIMESTAMP(@d0 - INTERVAL 7 DAY, '15:00:00'), 'Ingreso a planta'),
 (12, 5, 'RECIBIDO',   'EN_CALIDAD', TIMESTAMP(@d0 - INTERVAL 6 DAY, '08:00:00'), 'Inicio de evaluación'),
 (12, 5, 'EN_CALIDAD', 'RECHAZADO',  TIMESTAMP(@d0 - INTERVAL 6 DAY, '09:00:00'), 'Daño por hongos sobre el umbral permitido');
