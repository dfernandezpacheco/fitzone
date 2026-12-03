-- 1. USUARIOS (1 = ADMIN, 2 = RECEPCION, 3 = SOCIO)
INSERT INTO fitzone.usuario (id, usuario, password, rol) VALUES
    (1, 'admin', 'Admin12345678', 1),
    (2, 'recepcion', 'Recep12345678', 2),
    (3, 'carlos.ruiz@fitzone.es', 'Socio12345678', 3),
    (4, 'laura.gomez@fitzone.es', 'Socio12345678', 3),
    (5, 'javier.martin@fitzone.es', 'Socio12345678', 3),
    (6, 'elena.torres@fitzone.es', 'Socio12345678', 3)
ON CONFLICT (id) DO NOTHING;

-- 2. PLANES (0=BASICO, 1=ESTUDIANTE, 2=FAMILIAR, 3=PREMIUM, 4=VIP)
INSERT INTO fitzone.plan (id, nombre, precio_mesual, tipo) VALUES
    (1, 'Cuota Sala', 24.90, 0),
    (2, 'Cuota Estudiante', 19.90, 1),
    (3, 'Cuota Total', 34.90, 3),
    (4, 'Cuota Pro + Coach', 54.90, 4)
ON CONFLICT (id) DO NOTHING;

-- 3. SOCIOS (con DNIs y matrículas válidas)
INSERT INTO fitzone.socio (id, dni, nombre, apellidos, email, telefono, fecha_alta, activo, matricula, id_usuario, id_plan) VALUES
    (1, '12345678Z', 'Carlos', 'Ruiz Navarro', 'carlos.ruiz@fitzone.es', '611223344', CURRENT_DATE - INTERVAL '90 days', TRUE, '1234BCD', 3, 3),
    (2, '87654321X', 'Laura', 'Gómez Serrano', 'laura.gomez@fitzone.es', '622334455', CURRENT_DATE - INTERVAL '60 days', TRUE, '5678FGH', 4, 4),
    (3, '11223344B', 'Javier', 'Martín López', 'javier.martin@fitzone.es', '633445566', CURRENT_DATE - INTERVAL '45 days', TRUE, NULL, 5, 1),
    (4, '44556677L', 'Elena', 'Torres Gil', 'elena.torres@fitzone.es', '644556677', CURRENT_DATE - INTERVAL '120 days', FALSE, '9012JKL', 6, 2)
ON CONFLICT (id) DO NOTHING;

-- 4. MONITORES
INSERT INTO fitzone.monitor (id, nombre, apellido, telefono) VALUES
    (1, 'Marcos', 'Delgado', 655112233),
    (2, 'Sofía', 'Herrera', 666223344),
    (3, 'Diego', 'Mendoza', 677334455)
ON CONFLICT (id) DO NOTHING;

-- 5. ACTIVIDADES (pasadas, de hoy y próximas)
INSERT INTO fitzone.actividad (id, nombre, hora, duracion, sala, aforo_maximo, dia, id_monitor) VALUES
    (1, 'Body Pump', '10:00:00', '00:55:00', 'Sala 1', 20, (CURRENT_DATE - INTERVAL '3 days') + TIME '10:00:00', 1),
    (2, 'Ciclo Indoor', '18:30:00', '00:45:00', 'Sala Ciclo', 25, (CURRENT_DATE - INTERVAL '1 day') + TIME '18:30:00', 2),
    (3, 'HIIT Functional', '19:00:00', '00:45:00', 'Box Funcional', 16, CURRENT_DATE + TIME '19:00:00', 3),
    (4, 'Pilates Mat', '10:30:00', '00:55:00', 'Sala 2', 18, (CURRENT_DATE + INTERVAL '1 day') + TIME '10:30:00', 2),
    (5, 'GAP', '17:30:00', '00:45:00', 'Sala 1', 20, (CURRENT_DATE + INTERVAL '2 days') + TIME '17:30:00', 1),
    (6, 'Yoga Vinyasa', '11:00:00', '01:00:00', 'Sala 2', 15, (CURRENT_DATE + INTERVAL '3 days') + TIME '11:00:00', 2)
ON CONFLICT (id) DO NOTHING;

-- 6. RESERVAS
INSERT INTO fitzone.reserva (id, fecha_reserva, estado, id_socio, id_actividad, asistio) VALUES
    (1, CURRENT_TIMESTAMP - INTERVAL '5 days', TRUE, 1, 1, TRUE),
    (2, CURRENT_TIMESTAMP - INTERVAL '3 days', TRUE, 1, 2, TRUE),
    (3, CURRENT_TIMESTAMP - INTERVAL '1 day', TRUE, 1, 4, NULL),
    (4, CURRENT_TIMESTAMP - INTERVAL '1 day', TRUE, 2, 3, NULL),
    (5, CURRENT_TIMESTAMP - INTERVAL '2 days', TRUE, 3, 3, NULL)
ON CONFLICT (id) DO NOTHING;

-- 7. CUOTAS (mes actual: Carlos y Laura pagadas; Javier pendiente)
INSERT INTO fitzone.cuota (id, mes, anio, importe, estado, fecha_pago, id_socio) VALUES
    (1, EXTRACT(MONTH FROM CURRENT_DATE)::INT, EXTRACT(YEAR FROM CURRENT_DATE)::INT, 34.90, 'PAGADO', CURRENT_TIMESTAMP - INTERVAL '2 days', 1),
    (2, EXTRACT(MONTH FROM CURRENT_DATE)::INT, EXTRACT(YEAR FROM CURRENT_DATE)::INT, 54.90, 'PAGADO', CURRENT_TIMESTAMP - INTERVAL '1 day', 2),
    (3, EXTRACT(MONTH FROM CURRENT_DATE)::INT, EXTRACT(YEAR FROM CURRENT_DATE)::INT, 24.90, 'PENDIENTE', NULL, 3),
    (4, EXTRACT(MONTH FROM CURRENT_DATE - INTERVAL '1 month')::INT, EXTRACT(YEAR FROM CURRENT_DATE - INTERVAL '1 month')::INT, 19.90, 'PENDIENTE', NULL, 4)
ON CONFLICT (id) DO NOTHING;

-- 8. ACCESOS DE EJEMPLO
INSERT INTO fitzone.acceso (id, fecha_hora_entrada, hora_salida, tipo_resultado, motivo_denegacion, "ticket parking", id_socio) VALUES
    (1, CURRENT_TIMESTAMP - INTERVAL '2 hours', CURRENT_TIMESTAMP - INTERVAL '45 minutes', 'PERMITIDO', NULL, TRUE, 1),
    (2, CURRENT_TIMESTAMP - INTERVAL '30 minutes', NULL, 'PERMITIDO', NULL, TRUE, 2)
ON CONFLICT (id) DO NOTHING;

-- SINCRONIZAR SECUENCIAS PARA EVITAR COLISIONES AL CREAR NUEVOS REGISTROS
SELECT setval(pg_get_serial_sequence('fitzone.usuario', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.usuario), 1));
SELECT setval(pg_get_serial_sequence('fitzone.plan', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.plan), 1));
SELECT setval(pg_get_serial_sequence('fitzone.socio', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.socio), 1));
SELECT setval(pg_get_serial_sequence('fitzone.monitor', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.monitor), 1));
SELECT setval(pg_get_serial_sequence('fitzone.actividad', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.actividad), 1));
SELECT setval(pg_get_serial_sequence('fitzone.reserva', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.reserva), 1));
SELECT setval(pg_get_serial_sequence('fitzone.cuota', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.cuota), 1));
SELECT setval(pg_get_serial_sequence('fitzone.acceso', 'id'), COALESCE((SELECT MAX(id) FROM fitzone.acceso), 1));