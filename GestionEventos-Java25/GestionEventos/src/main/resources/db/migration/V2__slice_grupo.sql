-- V2: ajuste propio del slice de autenticación/usuarios (compatible con V1).
-- Asegura la secuencia usada por la entidad Usuario y mantiene el esquema existente sin borrar tablas.

CREATE SEQUENCE IF NOT EXISTS sequence_usuario START WITH 1 INCREMENT BY 1;

-- Refuerzo de integridad para la tabla de usuarios (idempotente en H2/PostgreSQL).
-- La tabla y las columnas principales ya existen en V1; aquí no se eliminan tablas ni se insertan datos de test.
ALTER TABLE usuario ALTER COLUMN username SET NOT NULL;
ALTER TABLE usuario ALTER COLUMN email SET NOT NULL;
ALTER TABLE usuario ALTER COLUMN password SET NOT NULL;
ALTER TABLE usuario ALTER COLUMN rol SET NOT NULL;
