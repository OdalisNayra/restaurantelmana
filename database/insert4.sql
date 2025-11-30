INSERT INTO public.items_pedido (
    id_item,
    id_pedido,
    id_producto,
    cantidad,
    precio_unitario,
    estado
) VALUES
    (7,  6,  1,  2,  4.50, 'pendiente'),
    (8,  6, 12,  1, 11.50, 'pendiente'),
    (9,  6, 13,  1, 11.50, 'pendiente'),
    (10, 7,  1,  2,  4.50, 'pendiente'),
    (11, 9, 12,  3, 11.50, 'pendiente'),
    (12,10, 12,  1, 11.50, 'pendiente'),
    (13,10,  2,  3,  5.00, 'pendiente'),
    (14,10, 13,  1, 11.50, 'pendiente');

INSERT INTO notas_pago (monto_total, estado, usuario_mozo)
VALUES (50.00, 'pendiente', 'mozo');
SELECT id_nota, fecha_hora, monto_total, estado, usuario_mozo
FROM notas_pago;

SELECT id_item, id_pedido, cantidad, estado
FROM items_pedido
WHERE id_pedido = 13;

SELECT id_nota, monto_total, estado, usuario_mozo
FROM notas_pago;

