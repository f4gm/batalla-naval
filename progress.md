# Progreso — Batalla Naval

> Bitácora de avance del proyecto. Actualizar al completar cada paso.

## Estado actual

- **Fase:** Etapa 1 (desarrollo en paralelo) / Etapa 2 parcial (integración pendiente).
- **Último avance:** Persistencia y lógica de sesión listas (`GameSaveRepository` + `GameSessionService`) con pruebas pasando; falta integrar HU-5/HU-6 en la UI y conectar el juego completo.

## Registro

| Fecha | Responsable | Cambio | Estado |
|---|---|---|---|
| 2026-05-15 | Estudiante 2 | Base JavaFX/Maven, navegación (`Navigator`), vistas Welcome/Rules y estructura inicial. | Completado |
| 2026-05-15 | Estudiante 3 | Módulo de persistencia desacoplado (SRP/DIP): `TextFileStore`/`FileTextStore` para CRUD de texto plano, `PersistenceException` (propia/marcada). | Completado |
| 2026-05-15 | Estudiante 3 | Pruebas unitarias de `FileTextStore` (CRUD + `IllegalArgumentException` + `PersistenceException` envolviendo `IOException`). | Completado |
| 2026-05-15 | Estudiante 3 | Ajuste de `pom.xml` (Surefire) para ejecutar JUnit 5 con Maven. | Completado |
| 2026-05-15 | Estudiante 3 | `ObjectStore`/`FileObjectStore` para serialización de objetos (`Serializable`) con try-with-resources y envoltura de `IOException`/`ClassNotFoundException`. | Completado |
| 2026-05-15 | Estudiante 3 | Pruebas unitarias de `FileObjectStore` (guardar/cargar, archivo inexistente, tipo incompatible). | Completado |
| 2026-05-15 | Estudiante 2 | Figuras 2D (`ShipFactory`), `Game.fxml`/`GameController` inicial y `TestShips`. | En progreso |
| 2026-12-16 | Estudiante 1 | Dominio del juego: `Board`, `Ship`, `Coordinate`, `Game`, enums, excepciones de dominio y `RandomShotStrategy`; pruebas unitarias de dominio. | Completado |
| 2026-12-16 | Estudiante 3 | Limpieza inicial: eliminación de directorios vacíos `model/` y `model/exception/`. | Completado |
| 2026-12-16 | Estudiante 3 | `GameState` (snapshot serializable) y constructor de restauración en `Game` para reanudar partidas. | Completado |
| 2026-12-16 | Estudiante 3 | Repositorio de guardado: `PlayerStats`, `GameSaveRepository`, `FileGameSaveRepository` (estado serializable + stats en texto plano). | Completado |
| 2026-12-16 | Estudiante 3 | Reorganización de paquetes: `domain/board`, `domain/ship`, `domain/shot`, `domain/persistence` (persistencia específica del juego) y `persistence` (stores genéricos). | Completado |
| 2026-12-16 | Estudiante 3 | Documentación Javadoc (inglés) por lotes: lote 1 (`persistence`/`domain.persistence`), lote 2 (`domain`), lote 3 (`controller`/`ui.figures`), lote 4 (`ui.navigation`/`Main`/`Launcher`). | Completado (pendiente que el estudiante pegue/aplique en código) |
| 2026-12-17 | Estudiante 3 | `SavedGame` y `GameSessionService` para HU-6/HU-5 (detectar partida reanudable, guardar snapshot + stats, restaurar `Game`). | Completado |
| 2026-12-17 | Estudiante 3 | Pruebas unitarias de `FileGameSaveRepository` y `GameSessionService` (incluye caso de partida terminada que no se reanuda). | Completado |
| 2026-12-17 | Estudiante 3 | Ajuste de API sugerido para integración UI: crear `Shot` (coordenada + resultado) y hacer que `playMachineTurn()` devuelva `List<Shot>`; `playerShoot` se mantiene devolviendo `ShotResult`. | Pendiente de aplicar |

## Próximos pasos sugeridos

- [x] Implementar CRUD de texto plano (`TextFileStore`/`FileTextStore`).
- [x] Implementar serialización de objetos (`ObjectStore`/`FileObjectStore`).
- [x] Definir `PersistenceException` y cubrir excepciones marcadas/no marcadas/propias.
- [x] Crear `GameState` y repositorio de guardado de partida (HU-5).
- [x] Preparar Javadoc en inglés por lotes para todo el código fuente (pendiente aplicar en los `.java`).
- [x] Agregar pruebas unitarias de `FileGameSaveRepository` (guardar/cargar, archivo corrupto, borrado).
- [x] Implementar lógica de sesión HU-6/HU-5: detectar partida reanudable, guardar y restaurar (`GameSessionService`).
- [ ] Conectar decisión de inicio HU-6 en la UI (preguntar continuar/nueva partida al iniciar).
- [ ] Integrar guardado automático después de cada jugada humana y de la máquina (HU-5).
- [ ] Aplicar ajuste de dominio para UI: `Shot` record y `playMachineTurn()` -> `List<Shot>` (con actualización de `GameTest`).
- [ ] Conectar UI (`GameController`) con dominio (`Game`/`Board`) y persistencia.
- [ ] Revisar detalles de configuración: paquete de `Launcher.java`, `mainClass` en `pom.xml`, `module-info.java`.
- [ ] Coordinar definición de “barcos hundidos” para el archivo plano (convención de conteo).