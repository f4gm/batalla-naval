# Progreso — Batalla Naval

> Bitácora de avance del proyecto. Actualizar al completar cada paso.

## Estado actual

- **Fase:** Etapa 0 / Etapa 1C (inicio de persistencia) — modelo del juego aún no definido (Estudiante 1).
- **Último avance:** Se definió y validó la base de persistencia (CRUD de archivos de texto plano + serialización de objetos) con pruebas unitarias.

## Registro

| Fecha | Responsable | Cambio | Estado |
|---|---|---|---|
| 2026-05-15 | Estudiante 3 | Diseño de módulo de persistencia desacoplado (SRP/DIP): `TextFileStore`/`FileTextStore` para CRUD de texto plano, `PersistenceException` (propia/marcada). | Completado |
| 2026-05-15 | Estudiante 3 | Pruebas unitarias de `FileTextStore` (CRUD + `IllegalArgumentException` + `PersistenceException` envolviendo `IOException`). | Completado |
| 2026-05-15 | Estudiante 3 | Ajuste de `pom.xml` (surefire) para ejecutar JUnit 5 con Maven. | Completado |
| 2026-05-15 | Estudiante 3 | Diseño/guía de `ObjectStore`/`FileObjectStore` para serialización de objetos (`Serializable`) con try-with-resources y envoltura de `IOException`/`ClassNotFoundException`. | En progreso (implementación/prueba por parte del estudiante) |

## Próximos pasos sugeridos

- [x] Implementar `TextFileStore` (interfaz) y `FileTextStore` (implementación) para CRUD de texto plano.
- [x] Definir `PersistenceException` (excepción propia).
- [x] Agregar pruebas unitarias del CRUD de texto.
- [ ] Implementar `ObjectStore` (interfaz) y `FileObjectStore` (implementación) para objetos `Serializable`.
- [ ] Agregar pruebas unitarias de `FileObjectStore` (guardar/cargar, archivo inexistente, tipo incompatible).
- [ ] Crear un componente de datos del jugador (nickname + barcos hundidos) guardado en archivo plano (HU-5/HU-6).
- [ ] Cuando exista el modelo (Estudiante 1): crear repositorio de partida que use texto plano + serialización.
- [ ] Coordinar con Estudiante 1 que las clases del dominio a persistir implementen `Serializable` y `serialVersionUID`.
