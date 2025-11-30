SET client_encoding = 'UTF8';
SET standard_conforming_strings = 'on';
SELECT pg_catalog.set_config('search_path', '', false);

---------------------------------------------------------
-- TABLAS
---------------------------------------------------------

CREATE TABLE public.items_pedido (
    id_item integer NOT NULL,
    id_pedido integer,
    id_producto integer,
    cantidad integer NOT NULL,
    precio_unitario numeric(10,2) NOT NULL,
    estado character varying(20) DEFAULT 'pendiente'::character varying,
    CONSTRAINT items_pedido_cantidad_check CHECK ((cantidad > 0)),
    CONSTRAINT items_pedido_estado_check CHECK (
        ((estado)::text = ANY (
            (ARRAY[
                'pendiente'::character varying,
                'entregado'::character varying,
                'anulado'::character varying
            ])::text[]
        ))
    )
);

CREATE TABLE public.nota_pago_items (
    id_nota integer NOT NULL,
    id_item integer NOT NULL
);

CREATE TABLE public.notas_pago (
    id_nota integer NOT NULL,
    fecha_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    monto_total numeric(10,2) NOT NULL,
    estado character varying(20) DEFAULT 'pendiente'::character varying,
    usuario_mozo character varying(50),
    CONSTRAINT notas_pago_estado_check CHECK (
        ((estado)::text = ANY (
            (ARRAY[
                'pendiente'::character varying,
                'pagado'::character varying,
                'no_pagado'::character varying
            ])::text[]
        ))
    )
);

CREATE TABLE public.pedidos (
    id_pedido integer NOT NULL,
    numero_mesa integer NOT NULL,
    usuario_mozo character varying(50),
    fecha_hora timestamp without time zone DEFAULT CURRENT_TIMESTAMP,
    estado character varying(20) DEFAULT 'activo'::character varying,
    CONSTRAINT pedidos_estado_check CHECK (
        ((estado)::text = ANY (
            (ARRAY[
                'activo'::character varying,
                'anulado'::character varying,
                'cancelado'::character varying
            ])::text[]
        ))
    )
);

CREATE TABLE public.productos (
    id_producto integer NOT NULL,
    nombre character varying(100) NOT NULL,
    descripcion text,
    precio numeric(10,2) NOT NULL,
    stock integer NOT NULL,
    tipo character varying(20) NOT NULL,
    disponible boolean DEFAULT true,
    CONSTRAINT productos_stock_check CHECK ((stock >= 0)),
    CONSTRAINT productos_tipo_check CHECK (
        ((tipo)::text = ANY (
            (ARRAY[
                'entrada'::character varying,
                'plato_principal'::character varying,
                'desayuno'::character varying,
                'adicional'::character varying
            ])::text[]
        ))
    )
);

CREATE TABLE public.usuarios (
    usuario character varying(50) NOT NULL,
    contrasena character varying(100) NOT NULL,
    nombre_completo character varying(100) NOT NULL,
    tipo_usuario character varying(20) NOT NULL,
    estado character varying(10) NOT NULL,
    CONSTRAINT tipo_usuarios_check CHECK (
        ((tipo_usuario)::text = ANY (
            ARRAY[
                ('administrador'::character varying)::text,
                ('mozo'::character varying)::text,
                ('cocina'::character varying)::text
            ]
        ))
    ),
    CONSTRAINT usuarios_estado_check CHECK (
        ((estado)::text = ANY (
            (ARRAY[
                'activo'::character varying,
                'inactivo'::character varying
            ])::text[]
        ))
    )
);

---------------------------------------------------------
-- SECUENCIAS
---------------------------------------------------------

CREATE SEQUENCE public.items_pedido_id_item_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.notas_pago_id_nota_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.pedidos_id_pedido_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.productos_id_producto_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

---------------------------------------------------------
-- SECUENCIAS ASOCIADAS A COLUMNAS (OWNED BY + DEFAULT)
---------------------------------------------------------

ALTER SEQUENCE public.items_pedido_id_item_seq
    OWNED BY public.items_pedido.id_item;

ALTER SEQUENCE public.notas_pago_id_nota_seq
    OWNED BY public.notas_pago.id_nota;

ALTER SEQUENCE public.pedidos_id_pedido_seq
    OWNED BY public.pedidos.id_pedido;

ALTER SEQUENCE public.productos_id_producto_seq
    OWNED BY public.productos.id_producto;

ALTER TABLE ONLY public.items_pedido
    ALTER COLUMN id_item
    SET DEFAULT nextval('public.items_pedido_id_item_seq'::regclass);

ALTER TABLE ONLY public.notas_pago
    ALTER COLUMN id_nota
    SET DEFAULT nextval('public.notas_pago_id_nota_seq'::regclass);

ALTER TABLE ONLY public.pedidos
    ALTER COLUMN id_pedido
    SET DEFAULT nextval('public.pedidos_id_pedido_seq'::regclass);

ALTER TABLE ONLY public.productos
    ALTER COLUMN id_producto
    SET DEFAULT nextval('public.productos_id_producto_seq'::regclass);

---------------------------------------------------------
-- CLAVES PRIMARIAS
---------------------------------------------------------

ALTER TABLE ONLY public.items_pedido
    ADD CONSTRAINT items_pedido_pkey PRIMARY KEY (id_item);

ALTER TABLE ONLY public.nota_pago_items
    ADD CONSTRAINT nota_pago_items_pkey PRIMARY KEY (id_nota, id_item);

ALTER TABLE ONLY public.notas_pago
    ADD CONSTRAINT notas_pago_pkey PRIMARY KEY (id_nota);

ALTER TABLE ONLY public.pedidos
    ADD CONSTRAINT pedidos_pkey PRIMARY KEY (id_pedido);

ALTER TABLE ONLY public.productos
    ADD CONSTRAINT productos_pkey PRIMARY KEY (id_producto);

ALTER TABLE ONLY public.usuarios
    ADD CONSTRAINT usuarios_pkey PRIMARY KEY (usuario);

---------------------------------------------------------
-- CLAVES FORÁNEAS
---------------------------------------------------------

ALTER TABLE ONLY public.items_pedido
    ADD CONSTRAINT items_pedido_id_pedido_fkey
        FOREIGN KEY (id_pedido)
        REFERENCES public.pedidos(id_pedido);

ALTER TABLE ONLY public.items_pedido
    ADD CONSTRAINT items_pedido_id_producto_fkey
        FOREIGN KEY (id_producto)
        REFERENCES public.productos(id_producto);

ALTER TABLE ONLY public.nota_pago_items
    ADD CONSTRAINT nota_pago_items_id_item_fkey
        FOREIGN KEY (id_item)
        REFERENCES public.items_pedido(id_item);

ALTER TABLE ONLY public.nota_pago_items
    ADD CONSTRAINT nota_pago_items_id_nota_fkey
        FOREIGN KEY (id_nota)
        REFERENCES public.notas_pago(id_nota);

ALTER TABLE ONLY public.notas_pago
    ADD CONSTRAINT notas_pago_usuario_mozo_fkey
        FOREIGN KEY (usuario_mozo)
        REFERENCES public.usuarios(usuario);

ALTER TABLE ONLY public.pedidos
    ADD CONSTRAINT pedidos_usuario_mozo_fkey
        FOREIGN KEY (usuario_mozo)
        REFERENCES public.usuarios(usuario);

---------------------------------------------------------
-- VALORES ACTUALES DE LAS SECUENCIAS (SEGÚN DUMP)
-- Esto se aplica DESPUÉS de cargar los datos.
---------------------------------------------------------

SELECT pg_catalog.setval('public.items_pedido_id_item_seq', 14, true);
SELECT pg_catalog.setval('public.notas_pago_id_nota_seq', 1, false);
SELECT pg_catalog.setval('public.pedidos_id_pedido_seq', 10, true);
SELECT pg_catalog.setval('public.productos_id_producto_seq', 13, true);
