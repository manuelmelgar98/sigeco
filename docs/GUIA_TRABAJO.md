# Guía de trabajo del equipo

## Tu rol
Eres **Desarrollador(a) Full Stack** en el equipo *Ventas & Operaciones*. Recibes trabajo por el **backlog de Jira**. Nadie te va a explicar el código: lee, reproduce, pregunta (en el ticket) y entrega.

## Personas (ficticias) que aparecen en los tickets
| Nombre | Rol | Qué pide |
|---|---|---|
| Laura Méndez | Product Owner | Prioriza el backlog, escribe historias |
| Ricardo Salas | Tech Lead | Migraciones, deuda técnica, code review |
| Sofía Ortega | QA | Reporta bugs con pasos para reproducir |
| Jorge Pineda | Gerente de Ventas | Usuario de negocio, reporta lo que ve en piso |
| Patricia Ruiz | Contabilidad | Montos, IVA, reportes |
| Equipo de Seguridad TI | Auditoría | Vulnerabilidades |

## Flujo de un ticket
1. Toma el ticket de mayor prioridad del sprint/backlog y muévelo a **En curso**. Asígnatelo.
2. **Reproduce** el problema antes de tocar código (para bugs). Si no lo reproduces, comenta en el ticket qué intentaste.
3. Crea una rama desde `main`:
   - `bugfix/SIG-<n>-descripcion-corta`
   - `feature/SIG-<n>-descripcion-corta`
   - `chore/SIG-<n>-descripcion-corta` (migraciones, deuda técnica)
4. Commits con la clave al inicio: `SIG-12: valida stock antes de crear pedido`
5. Abre PR a `main` usando la plantilla (`.github/pull_request_template.md`).
6. Comenta en el ticket: causa raíz, solución, cómo se probó. Muévelo a **Listo** cuando el PR esté mergeado.

## Definition of Done
- [ ] Cumple los criterios de aceptación del ticket
- [ ] Respeta `docs/REGLAS_NEGOCIO.md`
- [ ] Prueba unitaria que falla antes del cambio y pasa después (bugs de backend)
- [ ] `mvnw test` y `ng build` pasan
- [ ] Sin `System.out.println` / `console.log` nuevos
- [ ] Ticket comentado con causa raíz y evidencia

## Reglas no escritas (que igual se cumplen)
- No mezclar una migración de versión con un bugfix en el mismo PR.
- Las migraciones grandes (Spring Boot 3, Angular) se hacen en sus propios tickets y en orden: revisa las dependencias entre tickets ("bloquea a").
- Si encuentras otro bug mientras trabajas, **no lo arregles de pasada**: crea un ticket nuevo.
