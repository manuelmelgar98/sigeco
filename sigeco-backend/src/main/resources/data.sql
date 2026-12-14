-- =====================================================================
-- Datos de prueba SIGECO (copia anonimizada de QA, actualizada 2026-12)
-- Los IDs se generan en el orden de insercion
-- =====================================================================

-- CLIENTES (ids 1..25)
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Abarrotes Don Chuy', 'AADC850101AB1', 'compras@donchuy.mx', '3312345678', 'MENUDEO', '2018-03-15', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Miscelánea García', 'GAMR900512KL2', 'rosa.garcia@gmail.com', '3398765432', 'MENUDEO', '2018-05-02', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Comercializadora del Bajío', 'CBA1203154T7', 'pedidos@cbajio.com.mx', '4771234567', 'MAYORISTA', '2018-07-20', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Tienda La Güera', 'TLG100820QW3', 'laguera@hotmail.com', '3311112222', 'MENUDEO', '2019-01-10', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Super Ramírez', 'SRA150301MN4', 'super.ramirez@outlook.com', '3322223333', 'MENUDEO', '2019-02-14', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Minisuper El Faro', 'MEF160415ZX5', 'elfaro@gmail.com', '3333334444', 'MENUDEO', '2019-04-01', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Abarrotes La Esperanza', 'ALE0909095P8', NULL, '3344445555', 'MAYORISTA', '2019-06-18', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Distribuidora Hernández', 'DHE1107079R2', 'ventas@dhernandez.mx', '3355556666', 'MAYORISTA', '2019-08-22', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Mayoreo Los Altos', 'MLA140210HJ6', 'contacto@mayoreoaltos.mx', '3786543210', 'MAYORISTA', '2019-09-30', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Tiendita Doña Mary', 'TDM170606AS7', 'donamary@yahoo.com', '3366667777', 'MENUDEO', '2020-01-15', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Central de Abastos Norte', 'CAN0805058K3', 'compras@abastosnorte.mx', '8112345678', 'MAYORISTA', '2020-02-28', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Abarrotes Martínez', 'AMA181111DF8', 'amartinez@gmail.com', '3377778888', 'MENUDEO', '2020-05-05', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Super Siete Mares', 'SSM190202GH9', 'sietemares@gmail.com', '3388889999', 'MENUDEO', '2020-07-19', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Comercial López e Hijos', 'CLH120909JK1', 'lopezehijos@prodigy.net.mx', '3399990000', 'MAYORISTA', '2020-09-09', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Tienda El Ahorro', 'TEA200101LZ2', 'elahorro@gmail.com', '3310101010', 'MENUDEO', '2021-01-11', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Miscelánea Lupita', 'MLU210303QA3', NULL, '3320202020', 'MENUDEO', '2021-03-03', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Abarrotes San Juan', 'ASJ210707WS4', 'sanjuan@gmail.com', '3330303030', 'MENUDEO', '2021-07-07', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Grupo Comercial Pacífico', 'GCP1006068ED5', 'compras@gcpacifico.mx', '6691234567', 'MAYORISTA', '2021-10-10', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Super Económico', 'SEC220202RF6', 'economico@hotmail.com', '3340404040', 'MENUDEO', '2022-02-02', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Tienda Rosita', 'TRO220505TG7', 'rosita@gmail.com', '3350505050', 'MENUDEO', '2022-05-05', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Abarrotes Vázquez', 'AVA230101YH8', 'avazquez@gmail.com', '3360606060', 'MENUDEO', '2023-01-01', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Bodega Occidente', 'BOC1508088UJ9', 'bodega@occidente.mx', '3370707070', 'MAYORISTA', '2023-06-15', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Minisuper Torres', 'MTO240303IK1', 'torres.mini@gmail.com', '3380808080', 'MENUDEO', '2024-03-03', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Tienda Zapata', 'TZA250404OL2', 'zapata@gmail.com', '3390909090', 'MENUDEO', '2025-04-04', true);
INSERT INTO cliente (nombre, rfc, email, telefono, tipo, fecha_alta, activo) VALUES ('Abarrotes Yolanda', 'AYO260101PM3', 'yolanda@gmail.com', '3311223344', 'MENUDEO', '2026-01-01', true);

-- PRODUCTOS (ids 1..15)
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('ACE-001', 'Aceite vegetal 1L', 'Aceite comestible', 42.50, 300, 50, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('ARR-001', 'Arroz 1kg', 'Arroz super extra', 28.90, 500, 100, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('FRI-001', 'Frijol negro 1kg', 'Frijol negro seleccionado', 34.00, 400, 80, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('AZU-001', 'Azúcar estándar 2kg', 'Azúcar estándar', 52.00, 250, 50, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('HAR-001', 'Harina de trigo 1kg', 'Harina para todo uso', 24.50, 350, 60, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('CAF-001', 'Café molido 500g', 'Café tostado y molido', 115.00, 120, 30, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('LEC-001', 'Leche entera 1L', 'Leche UHT', 26.00, 600, 100, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('ATU-001', 'Atún en agua 140g', 'Atún aleta amarilla', 21.50, 800, 150, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('PAS-001', 'Pasta spaghetti 200g', 'Pasta de sémola', 12.80, 700, 100, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('DET-001', 'Detergente en polvo 1kg', 'Detergente multiusos', 48.00, 15, 40, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('JAB-001', 'Jabón de tocador 3 pzas', 'Jabón neutro', 39.90, 200, 50, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('PAP-001', 'Papel higiénico 12 rollos', 'Hoja doble', 98.00, 8, 30, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('SAL-001', 'Sal de mesa 1kg', 'Sal yodatada', 11.50, 450, 50, true);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('REF-003', 'Refresco cola 3L (DESCONTINUADO)', 'Ya no lo surte el proveedor', 45.00, 0, 0, false);
INSERT INTO producto (codigo, nombre, descripcion, precio, stock, stock_minimo, activo) VALUES ('CER-001', 'Cereal de maíz 500g', 'Hojuelas de maíz', 56.00, 180, 40, true);

-- PEDIDOS (ids 1..10)
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000001', 1,  '2026-10-05 10:15:00', 'ENTREGADO', 601.00, 96.16, 0, 697.16);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000002', 3,  '2026-10-18 12:30:00', 'ENTREGADO', 5290.00, 846.40, 613.64, 5522.76);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000003', 5,  '2026-11-03 09:00:00', 'ENTREGADO', 575.00, 92.00, 0, 667.00);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000004', 3,  '2026-11-12 17:20:00', 'ENTREGADO', 4300.00, 688.00, 0, 4988.00);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000005', 9,  '2026-11-21 11:45:00', 'ENTREGADO', 4335.00, 693.60, 502.86, 4525.74);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000006', 2,  '2026-11-28 13:10:00', 'CANCELADO', 499.00, 79.84, 0, 578.84);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000007', 11, '2026-11-30 16:45:00', 'ENTREGADO', 5440.00, 870.40, 631.04, 5679.36);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000008', 4,  '2026-12-02 10:00:00', 'ENVIADO', 343.70, 54.992, 0, 398.692);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000009', 1,  '2026-12-09 15:30:00', 'NUEVO', 302.50, 48.40, 0, 350.90);
INSERT INTO pedido (folio, cliente_id, fecha, estado, subtotal, iva, descuento, total) VALUES ('PED-000010', 9,  '2026-12-11 09:40:00', 'NUEVO', 980.00, 156.80, 0, 1136.80);

-- DETALLES
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (1, 2, 10, 28.90, 289.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (1, 7, 12, 26.00, 312.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (2, 1, 100, 42.50, 4250.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (2, 4, 20, 52.00, 1040.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (3, 6, 5, 115.00, 575.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (4, 8, 200, 21.50, 4300.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (5, 2, 150, 28.90, 4335.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (6, 9, 30, 12.80, 384.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (6, 13, 10, 11.50, 115.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (7, 1, 80, 42.50, 3400.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (7, 3, 60, 34.00, 2040.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (8, 15, 4, 56.00, 224.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (8, 11, 3, 39.90, 119.70);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (9, 5, 10, 24.50, 245.00);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (9, 13, 5, 11.50, 57.50);
INSERT INTO pedido_detalle (pedido_id, producto_id, cantidad, precio_unitario, importe) VALUES (10, 12, 10, 98.00, 980.00);
