# Progreso — Batalla Naval

> Bitácora de avance del proyecto. Actualizar al completar cada paso.

## Estado actual

- **Fase:** Etapa 1 — dominio del juego casi completo (Estudiante 1) y persistencia en progreso (Estudiante 3).
- **Último avance:** Motor de partida completo: `Game` (turnos, disparos, victoria), patrón Strategy para la máquina (`ShotStrategy` / `RandomShotStrategy`). 43 pruebas unitarias en verde.

## Registro

| Fecha | Responsable | Cambio | Estado |
|---|---|---|---|
| 2026-05-15 | Estudiante 3 | Diseño de módulo de persistencia desacoplado (SRP/DIP): `TextFileStore`/`FileTextStore` para CRUD de texto plano, `PersistenceException` (propia/marcada). | Completado |
| 2026-05-15 | Estudiante 3 | Pruebas unitarias de `FileTextStore` (CRUD + `IllegalArgumentException` + `PersistenceException` envolviendo `IOException`). | Completado |
| 2026-05-15 | Estudiante 3 | Ajuste de `pom.xml` (surefire) para ejecutar JUnit 5 con Maven. | Completado |
| 2026-05-15 | Estudiante 3 | Diseño/guía de `ObjectStore`/`FileObjectStore` para serialización de objetos (`Serializable`) con try-with-resources y envoltura de `IOException`/`ClassNotFoundException`. | En progreso (implementación/prueba por parte del estudiante) |
| 2026-12-16 | Estudiante 1 | Dominio: `Coordinate` (record validado), `ShipType` (enum con tamaños). Pruebas `CoordinateTest`, `ShipTypeTest`. | Completado |
| 2026-12-16 | Estudiante 1 | Dominio: `Orientation`, `ShotResult`, `Ship` (copia defensiva, fábrica `create`, hundido por casillas tocadas). Prueba `ShipTest`. | Completado |
| 2026-12-16 | Estudiante 1 | Dominio: `Board` (colocación validada, disparos, victoria, colocación aleatoria con `Map`/`Set`), excepciones `InvalidPlacementException` (marcada) e `InvalidShotException` (no marcada). Prueba `BoardTest`. | Completado |
| 2026-12-16 | Estudiante 1 | Patrón Strategy: `ShotStrategy` (interfaz) y `RandomShotStrategy` (disparo aleatorio sin repetir). Prueba `RandomShotStrategyTest`. | Completado |
| 2026-12-16 | Estudiante 1 | Dominio: `Game` con `Turn` y `GameStatus` (turnos, agua pasa turno, tocado mantiene turno, `playMachineTurn` ejecuta toda la jugada, victoria). Prueba `GameTest`. | Completado |

## Pendientes del dominio (Estudiante 1)

- [ ] Validar que la flota tenga los 10 barcos del enunciado antes de iniciar la partida (HU-1).
- [ ] Permitir quitar o mover barcos antes de jugar, y bloquear cambios al iniciar (HU-1).
- [ ] Hacer que `Game` rechace tableros sin flota completa.
- [ ] Decidir cómo guardar el estado de `Game`, porque `RandomShotStrategy` contiene un `Random` no serializable (HU-5).
- [ ] Opcional: usar una pila o cola para el historial de jugadas (requisito de estructuras de datos).
- [ ] Revisar Javadoc de todas las clases del dominio.
- [ ] Crear la rama `feature/dominio-estudiante1` y abrir un Pull Request.

## Próximos pasos sugeridos

- [x] Implementar `TextFileStore` (interfaz) y `FileTextStore` (implementación) para CRUD de texto plano.
- [x] Definir `PersistenceException` (excepción propia).
- [x] Agregar pruebas unitarias del CRUD de texto.
- [ ] Implementar `ObjectStore` (interfaz) y `FileObjectStore` (implementación) para objetos `Serializable`.
- [ ] Agregar pruebas unitarias de `FileObjectStore` (guardar/cargar, archivo inexistente, tipo incompatible).
- [ ] Crear un componente de datos del jugador (nickname + barcos hundidos) guardado en archivo plano (HU-5/HU-6).
- [ ] Cuando exista el modelo (Estudiante 1): crear repositorio de partida que use texto plano + serialización.
- [ ] Coordinar con Estudiante 1 que las clases del dominio a persistir implementen `Serializable` y `serialVersionUID`.
