# Arquitectura (estado actual)

```
[Angular 14 SPA] --HTTP JSON + JWT--> [Spring Boot 2.7 API] --JPA/Hibernate 5.6--> [H2 local | Oracle prod]
```

## Backend — `com.andina.sigeco`
| Paquete | Contenido |
|---|---|
| `config` | `SecurityConfig` (usuarios en memoria, JWT), `JwtUtil`, `JwtFilter`, `SwaggerConfig` |
| `controller` | REST: `/api/auth`, `/api/clientes`, `/api/productos`, `/api/pedidos`, `/api/reportes` |
| `service` | Lógica de negocio. `PedidoService` concentra cálculo de totales e inventario |
| `repository` | Spring Data JPA. `ClienteRepositoryImpl` tiene una query nativa "optimizada" |
| `model` | Entidades JPA. Montos en `Double`, fechas en `java.util.Date` |
| `dto` | Requests/responses |
| `util` | `FechaUtil` (formatos de fecha compartidos) |
| `exception` | `GlobalExceptionHandler`: todo error devuelve 500 |

Notas:
- Inyección por campo (`@Autowired`) en todo el proyecto.
- Las entidades se exponen directo en la API (no hay DTOs de respuesta).
- `open-in-view` activo: el lazy loading de `Pedido.detalles` depende de eso.

## Frontend — `src/app`
| Carpeta | Contenido |
|---|---|
| `components` | Una carpeta por pantalla (NgModule único `AppModule`, sin standalone) |
| `services` | Un servicio HTTP por recurso |
| `guards` | `AuthGuard` (class-based `CanActivate`) |
| `interceptors` | `AuthInterceptor` agrega el `Bearer` |
| `models` | Interfaces TypeScript |

Notas:
- Formularios mixtos: template-driven (clientes) y reactive (pedidos).
- Fechas con moment.js.
- `strict: false` en TypeScript.
