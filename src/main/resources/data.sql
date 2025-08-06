-- Insertar servicios iniciales
INSERT INTO servicios (nombre, descripcion, categoria, tipo_precio, precio_base, unidad, activo, fecha_creacion) VALUES
('Limpieza de Hogar', 'Limpieza completa de casa o departamento', 'LIMPIEZA', 'POR_HORA', 8000.0, 'hora', true, NOW()),
('Limpieza de Oficina', 'Limpieza de espacios de trabajo', 'LIMPIEZA', 'PRECIO_FIJO', 25000.0, 'oficina', true, NOW()),
('Cuidado de Niños', 'Cuidado profesional de niños en el hogar', 'BABYSITTING', 'POR_HORA', 6000.0, 'hora', true, NOW()),
('Mantenimiento de Jardín', 'Poda, riego y mantenimiento general', 'JARDINERIA', 'POR_HORA', 7000.0, 'hora', true, NOW())
ON CONFLICT DO NOTHING;