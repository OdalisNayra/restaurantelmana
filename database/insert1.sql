INSERT INTO public.usuarios (
    usuario,
    contrasena,
    nombre_completo,
    tipo_usuario,
    estado
) VALUES
    ('admin',  'admin123',  'Administrador',                'administrador', 'activo'),
    ('mozo',   'mozo123',   'Usuario Mozo de prueba',       'mozo',          'activo'),
    ('cocina', 'cocina123', 'Usuario Cocina de prueba',     'cocina',        'activo');

SELECT FROM usuarios;