-- ============================================================================
-- veterinary_seed.sql — datos demo para TU proyecto (Spring Boot + PostgreSQL)
-- Base de datos: veterinary
-- ----------------------------------------------------------------------------
-- Cómo se usa (en este orden):
--   1. En pgAdmin o psql:  CREATE DATABASE veterinary;
--   2. Arranca la app UNA vez (./gradlew bootRun): Hibernate crea las 6
--      tablas y el DataSeeder carga dueño, veterinario, servicios y mascota.
--   3. Importa este archivo (psql -U postgres -d veterinary -f
--      veterinary_seed.sql, o ábrelo en el Query Tool de pgAdmin y dale
--      ejecutar): agrega la cita con su detalle. Todo lo demás ya existe,
--      así que se salta solo y NO duplica nada.
--   4. Prueba el login: POST /auth/login  { "clientId": "OWN-001",
--      "password": "Vet1234!" }  y luego GET /appointments con el token.
-- ----------------------------------------------------------------------------
-- OJO: el SQL que te pasó tu compañera NO sirve para este proyecto: es un
-- volcado de MariaDB/MySQL de una app Laravel (PuppyCare), con otras tablas
-- (users, patients, roles...) y con datos reales de otras personas. Este
-- archivo sí es de TU esquema: propietarios, mascotas, veterinarios,
-- servicios, citas y citas_detalle.
-- Es seguro importarlo las veces que quieras: ON CONFLICT DO NOTHING.
-- ============================================================================

-- Dueño demo (el mismo del DataSeeder; la contraseña es "Vet1234!").
INSERT INTO propietarios (id_propietario, nombre, apellidos, telefono, correo_electronico, contrasena)
VALUES ('OWN-001', 'Carlos', 'Mendoza', '9991234567', 'carlos.mendoza@example.com',
        '$2a$10$wVkCAr2TNcFdOtWEqt33RejSZTaKH2X14k40Zt9UHHBagewmeRZ2m')
ON CONFLICT (id_propietario) DO NOTHING;

-- Veterinaria demo.
INSERT INTO veterinarios (id_veterinario, nombre, apellidos, especialidad, numero_licencia)
VALUES (1, 'Ana', 'García', 'Cirugía', 'VET-1001')
ON CONFLICT (id_veterinario) DO NOTHING;

-- Servicios demo (los mismos del DataSeeder).
INSERT INTO servicios (id_servicio, nombre, descripcion, precio) VALUES
(1, 'Consulta general', 'Revisión general de salud', 350.0),
(2, 'Vacunación', 'Vacuna antirrábica anual', 450.0),
(3, 'Desparasitación', 'Desparasitación interna y externa', 250.0),
(4, 'Análisis de laboratorio', 'Análisis de sangre y orina', 800.0),
(5, 'Cirugía menor', 'Cirugía menor con anestesia local', 2500.0)
ON CONFLICT (id_servicio) DO NOTHING;

-- Mascota demo.
INSERT INTO mascotas (id_mascota, nombre, especie, raza, edad, peso_kg, id_propietario)
VALUES (1, 'Firulais', 'Perro', 'Labrador', 3, 22.5, 'OWN-001')
ON CONFLICT (id_mascota) DO NOTHING;

-- Cita demo (maestro) con su detalle: esto es lo que el DataSeeder NO crea
-- y es lo que necesitas para enseñar el endpoint maestro-detalle en la defensa.
INSERT INTO citas (id_cita, id_mascota, id_veterinario, fecha_hora, motivo, estado, total)
VALUES (1, 1, 1, '2026-12-01 10:00:00', 'Revisión general', 'SCHEDULED', 350.0)
ON CONFLICT (id_cita) DO NOTHING;

INSERT INTO citas_detalle (id_detalle, id_cita, id_servicio, cantidad, precio_unitario, subtotal)
VALUES (1, 1, 1, 1, 350.0, 350.0)
ON CONFLICT (id_detalle) DO NOTHING;

-- Dejar las secuencias al corriente para que los próximos POST no choquen
-- con los ids que acabamos de meter a mano.
SELECT setval(pg_get_serial_sequence('veterinarios', 'id_veterinario'), COALESCE((SELECT MAX(id_veterinario) FROM veterinarios), 1));
SELECT setval(pg_get_serial_sequence('servicios', 'id_servicio'), COALESCE((SELECT MAX(id_servicio) FROM servicios), 1));
SELECT setval(pg_get_serial_sequence('mascotas', 'id_mascota'), COALESCE((SELECT MAX(id_mascota) FROM mascotas), 1));
SELECT setval(pg_get_serial_sequence('citas', 'id_cita'), COALESCE((SELECT MAX(id_cita) FROM citas), 1));
SELECT setval(pg_get_serial_sequence('citas_detalle', 'id_detalle'), COALESCE((SELECT MAX(id_detalle) FROM citas_detalle), 1));

-- Verificación rápida (descomenta si quieres ver los conteos):
-- SELECT 'propietarios', COUNT(*) FROM propietarios
-- UNION ALL SELECT 'mascotas', COUNT(*) FROM mascotas
-- UNION ALL SELECT 'veterinarios', COUNT(*) FROM veterinarios
-- UNION ALL SELECT 'servicios', COUNT(*) FROM servicios
-- UNION ALL SELECT 'citas', COUNT(*) FROM citas
-- UNION ALL SELECT 'citas_detalle', COUNT(*) FROM citas_detalle;
