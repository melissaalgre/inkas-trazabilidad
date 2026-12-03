-- =====================================================================
--  Inka's Berries - Script 03: Usuario de BD con mínimo privilegio
--  Buena práctica de seguridad: la aplicación NO se conecta como root.
--  - Sin DELETE: los registros operativos y la auditoría no se borran.
--  - Sin DDL (CREATE/DROP/ALTER).
--  Cambia la contraseña y colócala en src/main/resources/db-local.properties
--  o en la variable de entorno INKAS_DB_PASSWORD.
-- =====================================================================
CREATE USER IF NOT EXISTS 'inkas_app'@'localhost' IDENTIFIED BY 'Cambiar_Esta_Clave_2026';  -- cámbiala y ponla en db-local.properties

SET NAMES utf8mb4;
GRANT SELECT, INSERT, UPDATE ON inkas_trazabilidad.* TO 'inkas_app'@'localhost';

FLUSH PRIVILEGES;
