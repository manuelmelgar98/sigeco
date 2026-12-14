# SIGECO — Sistema de Gestión Comercial

**Distribuidora Andina S.A. de C.V.** · Área de Sistemas · Equipo *Ventas & Operaciones*

> Empresa ficticia. Este repositorio es un entorno de práctica que simula un sistema legacy en producción.

SIGECO es el sistema interno con el que los vendedores capturan pedidos de tiendas de abarrotes y mayoristas, administran el catálogo y generan el reporte de ventas mensual que usa Dirección Comercial para el cierre.

Está en producción desde 2018. Pasó por 4 desarrolladores distintos y nunca se refactorizó a fondo. Vas a encontrar código duplicado, `TODO`s de hace años, pruebas deshabilitadas y dependencias desactualizadas. **Bienvenido al equipo.**

---

## Stack actual

| Capa | Tecnología | Versión | Estado |
|---|---|---|---|
| Backend | Spring Boot | 2.7.18 | Fuera de soporte OSS (nov 2023) |
| Lenguaje | Java (target) | 11 | Se compila con JDK 11+ (probado en 21) |
| Seguridad | Spring Security `WebSecurityConfigurerAdapter` | 5.7 | Deprecado |
| JWT | jjwt | 0.9.1 | Abandonado, requiere JAXB |
| Docs API | Springfox Swagger | 2.9.2 | Abandonado, requiere hack de `ant_path_matcher` |
| BD (local) | H2 en memoria | 1.4.200 | CVE conocidas |
| BD (prod) | Oracle 19c | — | La config la tiene Infraestructura |
| Utilidades | commons-lang | 2.6 | Reemplazado por commons-lang3 |
| Frontend | Angular | 14.2 | Fuera de soporte (nov 2023) |
| RxJS | rxjs | 6.6.7 | |
| UI | Bootstrap | 4.6.2 | |
| Fechas | moment.js | 2.29.4 | En modo mantenimiento |

## Estructura

```
sigeco/
├── sigeco-backend/     API REST Spring Boot (puerto 8080)
├── sigeco-frontend/    SPA Angular (puerto 4200, proxy /api -> 8080)
└── docs/
    ├── REGLAS_NEGOCIO.md   Reglas de negocio vigentes (fuente de verdad)
    ├── GUIA_TRABAJO.md     Flujo de trabajo del equipo: Jira, ramas, PRs, DoD
    └── ARQUITECTURA.md     Mapa del código
```

## Cómo levantarlo

### Requisitos
- JDK 11 o superior (el equipo usa 21 localmente)
- Node 18/20 y npm (Angular 14 muestra un *warning* de versión de Node: es esperado)
- No necesitas Maven instalado: usa el wrapper `mvnw`.

### Backend
```powershell
cd sigeco-backend
.\mvnw.cmd spring-boot:run
```
- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Consola H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:sigecodb`, usuario `sa`, password en `application.properties`)

La BD es en memoria: **cada reinicio recarga `data.sql`** y pierdes lo que hayas capturado.

### Frontend
```powershell
cd sigeco-frontend
npm install
npm start
```
Abre http://localhost:4200

### Usuarios de prueba (solo local)
| Usuario | Password | Rol |
|---|---|---|
| admin | admin123 | ADMIN |
| vendedor | vendedor123 | VENDEDOR |

El token JWT dura 30 minutos.

## Datos de prueba relevantes
- 25 clientes; 6 son `MAYORISTA`. El cliente **#7 "Abarrotes La Esperanza"** y el **#16 "Miscelánea Lupita"** no tienen email.
- 15 productos; el **REF-003** está dado de baja (`activo = false`). DET-001 y PAP-001 están por debajo de su stock mínimo.
- 10 pedidos entre octubre y diciembre de 2026.

## Pruebas
```powershell
cd sigeco-backend
.\mvnw.cmd test
```
Sí, solo hay un `contextLoads`. `PedidoServiceTest` está `@Disabled` desde 2023.
