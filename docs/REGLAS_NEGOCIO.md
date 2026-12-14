# Reglas de negocio vigentes — SIGECO

Documento mantenido por **Dirección Comercial** (última revisión: Contabilidad, octubre 2026).
Si el código contradice este documento, **el documento manda** y el código tiene un bug.

## RN-01 Tipos de cliente
- `MENUDEO`: tiendas pequeñas. Precio de lista.
- `MAYORISTA`: distribuidores y centrales de abasto. Pueden tener descuento (RN-03).

## RN-02 Cálculo de un pedido
1. `importe` de cada partida = `precio unitario × cantidad`.
2. `subtotal` = suma de importes.
3. Se aplica el descuento si corresponde (RN-03) **sobre el subtotal**.
4. `IVA` = 16 % sobre (`subtotal − descuento`).
5. `total` = `subtotal − descuento + IVA`.
6. Todos los montos se guardan y muestran **redondeados a 2 decimales** (redondeo *half-up*, criterio del SAT).

## RN-03 Descuento por volumen a mayoristas
- 10 % para clientes `MAYORISTA` cuando el **subtotal antes de IVA** sea **mayor a $5,000.00**.
- Clientes `MENUDEO` nunca tienen descuento.

## RN-04 Inventario
- No se puede vender más de lo que hay en existencia. Si una partida no tiene stock suficiente, **no se crea el pedido** (ninguna partida se descuenta).
- Al **cancelar** un pedido se regresa al inventario lo que se había descontado.
- Un producto con stock por debajo de `stockMinimo` debe considerarse en **alerta de reabastecimiento**.

## RN-05 Estados del pedido
```
NUEVO ──► ENVIADO ──► ENTREGADO
  │          │
  └──────────┴──► CANCELADO
```
- Solo se pueden cancelar pedidos en `NUEVO` o `ENVIADO`.
- Un pedido `ENTREGADO` o `CANCELADO` ya no cambia de estado.

## RN-06 Catálogo
- Los productos no se borran físicamente: se dan de baja (`activo = false`).
- Un producto dado de baja **no debe aparecer** en el catálogo ni poder venderse. Sí se sigue viendo en pedidos históricos.

## RN-07 Clientes
- El RFC es obligatorio y único. Formato SAT: 12 caracteres para persona moral, 13 para persona física (`^[A-ZÑ&]{3,4}\d{6}[A-Z0-9]{3}$`).
- El email es opcional, pero si se captura debe ser válido.
- La búsqueda de clientes no distingue mayúsculas/minúsculas.

## RN-08 Reporte de ventas mensual
- Incluye todos los pedidos no cancelados cuya fecha esté entre el **primer día del mes a las 00:00:00** y el **último día del mes a las 23:59:59** (inclusive).
- Lo usa Dirección Comercial el día 1 de cada mes para el cierre.

## RN-09 Folios
- Formato `PED-000123`, consecutivo y **único**.
