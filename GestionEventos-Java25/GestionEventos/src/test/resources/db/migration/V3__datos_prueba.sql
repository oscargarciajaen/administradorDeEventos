-- Datos exclusivos para entorno de test (no se cargan en dev/prod).
-- Contraseña en claro de referencia para tests: "password123"
INSERT INTO usuario (id, username, email, password, rol)
VALUES (1000, 'organizador_test', 'organizador.test@example.com', '$2a$10$HR03BAuJzDMXmu6v0jeBN.5rZWgsa3KvnaxtT5.rG/5491F8NfdQK', 'ORGANIZADOR');

INSERT INTO usuario (id, username, email, password, rol)
VALUES (1001, 'participante_test', 'participante.test@example.com', '$2a$10$HR03BAuJzDMXmu6v0jeBN.5rZWgsa3KvnaxtT5.rG/5491F8NfdQK', 'PARTICIPANTE');

ALTER SEQUENCE sequence_usuario RESTART WITH 2000;
