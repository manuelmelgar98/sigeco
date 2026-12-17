# SIGECO — Sistema de Gestión Comercial

[![CI](https://github.com/manuelmelgar98/sigeco/actions/workflows/ci.yml/badge.svg)](https://github.com/manuelmelgar98/sigeco/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7%20→%203.x-6DB33F)
![Angular](https://img.shields.io/badge/Angular-14%20→%2018-DD0031)

## 📌 Sobre este proyecto (portafolio)

**SIGECO es una simulación de trabajo real sobre un sistema legacy.** La base de código parte de un estado *heredado* (tag [`v1.8.3-legacy`](https://github.com/manuelmelgar98/sigeco/tree/v1.8.3-legacy)) con **bugs, vulnerabilidades y deuda técnica sembrados a propósito**: inyección SQL, montos con `double`, rangos de fechas mal calculados, pruebas deshabilitadas y dependencias sin soporte.

Mi trabajo consiste en operar como desarrollador full stack de un equipo con Scrum:

- Tomar tickets de un backlog en **Jira** (bugs reportados por "usuarios", historias de negocio y migraciones técnicas) organizados en sprints
- **Reproducir y diagnosticar** cada problema, documentar la causa raíz y corregirlo con pruebas que lo demuestren
- **Migrar** el stack a versiones con soporte: Spring Boot 2.7 → 3.x, Java 11 → 21, Angular 14 → 18, springfox → springdoc, jjwt 0.9 → 0.12
- Entregar cada cambio por **Pull Request** con la CI en verde (GitHub Actions)

> *English:* SIGECO is a hands-on simulation of maintaining a legacy enterprise app (Spring Boot + Angular). The starting code intentionally contains bugs, security flaws and outdated dependencies; this repo documents how I diagnose, fix, test and modernize it ticket by ticket, through pull requests and CI.

### Progreso

**Sprint 1 — Cierre de diciembre** (15 al 28 de diciembre de 2026)

| Ticket | Tipo | Descripción | Estado | PR |
|---|---|---|---|---|
| SIG-26 | Migración | Eliminar commons-lang 2.6 (sin soporte) y usar `StringUtils` de Spring | ✅ Listo | [#1](https://github.com/manuelmelgar98/sigeco/pull/1) |
| SIG-6 | Bug · Seguridad | Inyección SQL en la búsqueda de clientes: consulta JPQL parametrizada | ✅ Listo | [#2](https://github.com/manuelmelgar98/sigeco/pull/2) |
| SIG-23 | Calidad | Pruebas unitarias de `PedidoService` y JaCoCo: cobertura de 12.5 % a 100 % | ✅ Listo | [#3](https://github.com/manuelmelgar98/sigeco/pull/3) |
| SIG-4 | Bug | Error 500 al crear pedido que, aun así, se guarda (pedidos duplicados): email opcional y `crear()` transaccional | ✅ Listo | [#4](https://github.com/manuelmelgar98/sigeco/pull/4) |
| SIG-5 | Bug | El reporte mensual excluía las ventas del último día del mes | ✅ Listo | [#5](https://github.com/manuelmelgar98/sigeco/pull/5) |
| SIG-24 | Seguridad | Quitar secretos del código: llave JWT y password de BD por variables de entorno, usuarios con BCrypt | ✅ Listo | [#7](https://github.com/manuelmelgar98/sigeco/pull/7) |
| SIG-7 | Bug | Descuento de mayorista calculado sobre el total con IVA: ahora sobre el subtotal, con el IVA después | ✅ Listo | [#8](https://github.com/manuelmelgar98/sigeco/pull/8) |
| SIG-9 | Bug | Cancelar no regresaba el inventario y no se respetaban los estados: stock restituido, RN-05 con 409/400 y botones según el estado | ✅ Listo | [#9](https://github.com/manuelmelgar98/sigeco/pull/9) |
| SIG-10 | Bug | Se aceptaban pedidos con cantidad 0 o negativa (el stock subía), sin cliente o sin partidas: 400 con un mensaje por campo y formulario validado | ✅ Listo | [#10](https://github.com/manuelmelgar98/sigeco/pull/10) |
| SIG-8 | Bug | Se vendía más de lo que había en existencia (stock negativo): RN-04 valida todas las partidas antes de descontar, 409 con el producto que falla y 400 si el producto no existe | ✅ Listo | [#11](https://github.com/manuelmelgar98/sigeco/pull/11) |
| SIG-14 | Bug | El detalle del pedido mostraba montos con decimales sueltos ($ 398.692): formato de moneda con 2 decimales, igual que en las demás pantallas | ✅ Listo | [#12](https://github.com/manuelmelgar98/sigeco/pull/12) |
| SIG-11 | Bug | La lista de clientes se saltaba los primeros 10 y la última página salía vacía: la API pagina desde 0 y la pantalla desde 1 (convertido en un solo lugar), 400 fuera de rango y búsqueda sin paginación | ✅ Listo | [#13](https://github.com/manuelmelgar98/sigeco/pull/13) |

**Backlog completo:** 13 bugs, 7 funcionalidades y 11 tareas de modernización. Las reglas de negocio de referencia están en [`docs/REGLAS_NEGOCIO.md`](docs/REGLAS_NEGOCIO.md).

---

**Distribuidora Andina S.A. de C.V.** · Área de Sistemas · Equipo *Ventas & Operaciones*

> Empresa ficticia. Lo que sigue es el README "interno" del sistema, tal como lo recibe un desarrollador nuevo.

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
Para desarrollo, arranca con el perfil `local`, que trae valores de desarrollo para todo lo que necesita:
```powershell
cd sigeco-backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=local"
```
- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Consola H2: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:sigecodb`, usuario `sa`; con el perfil `local` el password va vacío, salvo que definas `SIGECO_DB_PASSWORD`)

#### Variables de entorno
Los secretos no están en el código: se leen de variables de entorno. Fuera del perfil `local`, la aplicación **no arranca** si falta `SIGECO_JWT_SECRET`.

| Variable | Obligatoria | Descripción |
|---|---|---|
| `SIGECO_JWT_SECRET` | Sí | Llave para firmar los tokens JWT (HS256). Mínimo 32 caracteres. |
| `SIGECO_DB_PASSWORD` | Sí | Password de la base de datos. |
| `SIGECO_JWT_EXPIRACION_MINUTOS` | No | Duración del token en minutos (30 por defecto). |

La plantilla está en [`sigeco-backend/.env.example`](sigeco-backend/.env.example). Para arrancar sin el perfil `local`, define las variables en la misma terminal:
```powershell
cd sigeco-backend
$env:SIGECO_JWT_SECRET = "<una llave aleatoria de al menos 32 caracteres>"
$env:SIGECO_DB_PASSWORD = "<password de la BD>"
.\mvnw.cmd spring-boot:run
```
Para generar una llave aleatoria: `[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))`. Si copias `.env.example` a `.env` para guardar tus valores, ese archivo está en `.gitignore` y no se sube al repositorio.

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

Las contraseñas se guardan cifradas con BCrypt. El token JWT dura 30 minutos por defecto (`SIGECO_JWT_EXPIRACION_MINUTOS`).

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
