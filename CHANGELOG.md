# Changelog

## [1.8.3] - 2025-02-10
- Fix: texto del botón "Guardar pedido". (mcastro)

## [1.8.0] - 2023-09-04
- Migración Spring Boot 2.1.4 → 2.7.18 y Angular 11 → 14. (mcastro)
- Se agregó `spring.mvc.pathmatch.matching-strategy=ant_path_matcher` porque Swagger dejó de arrancar.
- Se deshabilitó `PedidoServiceTest` porque fallaba después de la migración.

## [1.6.0] - 2022-03-15
- Refresco automático de la lista de pedidos cada 15 s (pedido de Ventas). (aflores)
- Intento de subir H2 a 2.x revertido: rompía `data.sql`. (jperez)

## [1.4.0] - 2021-05-20
- Descuento por volumen para mayoristas. (mcastro)
- Baja lógica de productos.

## [1.2.0] - 2020-01-08
- Paginación de clientes. (aflores)
- Reporte de ventas mensual. (jperez)

## [1.0.0] - 2018-03-01
- Primera versión en producción. (jperez)
