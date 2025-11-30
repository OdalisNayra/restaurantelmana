INSERT INTO public.productos (
    id_producto,
    nombre,
    descripcion,
    precio,
    stock,
    tipo,
    disponible
) VALUES
    (1,  'Papa a la huancaina',
        'Papa con crema a base de aji escabeche',
        4.50, 50, 'entrada',         true),
    (12, 'Lomo saltado',
        'Lomo de res con papas, cebollas y tomates',
        11.50, 36, 'plato_principal', true),
    (2,  'Sopa de pollo',
        'Sopa de pollo con fideos, yuca, choclo, papa',
        5.00, 47, 'entrada',         true),
    (13, 'Tallarines verdes con bistec',
        'Tallarines verdes con bistec',
        11.50, 39, 'plato_principal', true);
