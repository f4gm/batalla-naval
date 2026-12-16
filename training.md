# Training — Batalla Naval

> Bitácora de aprendizaje. Cada entrada registra qué se aprendió, por qué se hizo así y dónde se aplica en el proyecto.

---

## 2026-05-15 — Persistencia: CRUD de archivos de texto y base de serialización (Estudiante 3)

### Contexto
El modelo del juego (Estudiante 1) aún no existe. Para no bloquearse, se empieza por la infraestructura de persistencia, que el enunciado exige: **archivos planos** (nickname y cantidad de barcos hundidos) y **archivos serializables** (tableros).

### Conceptos

#### 1. ¿Qué significa CRUD?
CRUD son las cuatro operaciones básicas sobre datos:
- **C**reate: crear/guardar datos por primera vez.
- **R**ead: leer datos existentes.
- **U**pdate: actualizar datos existentes.
- **D**elete: eliminar datos.

En archivos, Create y Update suelen resolverse con la misma operación (sobrescribir el archivo). Aun así, diseñamos la API de forma que esas cuatro intenciones queden claras.

#### 2. Archivos planos vs. serialización (dos mecanismos distintos)

| | Archivo plano (texto) | Serialización Java |
|---|---|---|
| **Qué guarda** | Texto legible (String). | Objetos Java completos (estado interno). |
| **Clases Java** | `Files`, `BufferedWriter/Reader`, `FileWriter/Reader`. | `ObjectOutputStream`, `ObjectInputStream`, interfaz `Serializable`. |
| **Uso en este proyecto** | Nickname y cantidad de barcos hundidos (HU-5). | Tableros/estado de la partida (HU-5). |
| **Ventaja** | Fácil de inspeccionar y depurar. | Permite reconstruir objetos complejos sin parsear texto manualmente. |
| **Requisito** | — | La clase a guardar debe implementar `java.io.Serializable` (y sus campos también). |

#### 3. Separación de responsabilidades (SRP) y Dependency Inversion (DIP)
- **SRP (Single Responsibility Principle):** la clase que sabe *cómo* leer/escribir un archivo no debe saber *qué* significa un nickname o un tablero. Solo maneja archivos.
- **DIP (Dependency Inversion Principle):** el resto del juego no debería depender directamente de `FileTextStore` (detalle concreto), sino de una abstracción (`TextFileStore`). Así, si mañana cambia la forma de guardar, el código que usa la interfaz no cambia.
  - Esto también facilita probar el juego con un almacenamiento "falso" en memoria durante pruebas.

Estructura propuesta:
```
persistence/
  TextFileStore.java          (interfaz = contrato/abstracción)
  FileTextStore.java          (implementación concreta con java.nio/java.io)
  ObjectSerializer.java       (guardar/cargar objetos Serializable)
  exception/
    PersistenceException.java (excepción propia del módulo)
```

#### 4. Excepciones: marcada, no marcada y propia (requisito del enunciado)
- **Marcada (checked):** el compilador obliga a manejarla. Ej.: `IOException` al leer/escribir archivos. Representa fallos esperables del entorno (disco, permisos).
- **No marcada (unchecked):** extiende `RuntimeException`. Ej.: `IllegalArgumentException` cuando se pasa una ruta nula/vacía. Representa un error de uso de la API (bug del programador).
- **Propia:** clase definida por el proyecto. Ej.: `PersistenceException`.

Decisión de diseño usada aquí:
- `PersistenceException extends Exception` → es **propia** y **marcada**. Quien la llama debe decidir cómo recuperarse (mostrar mensaje al usuario, etc.).
- Dentro de la implementación se captura `IOException` (marcada de Java) y se relanza como `PersistenceException`, agregando contexto.
- Se lanza `IllegalArgumentException` (no marcada) para argumentos inválidos (`null`/vacío).

Así se cumplen los tres tipos exigidos por el enunciado con un caso real.

#### 5. Por qué `java.nio.file.Files` y no solo `FileWriter`
`java.nio.file.Files` (NIO.2) ofrece métodos utilitarios simples (`readString`/`readAllLines`/`writeString`/`exists`/`deleteIfExists`) y trabaja con `Path`, lo que hace el código más claro. Para un CRUD de texto pequeño es suficiente y legible. (En Java 8 se usan `Files.readAllBytes`/`Files.write` o `BufferedReader/Writer`; en Java 11+ existen `readString`/`writeString`).

### Aplicación en el proyecto
- `TextFileStore`/`FileTextStore`: guardará nickname y cantidad de barcos hundidos (archivo plano, HU-5/HU-6).
- `ObjectSerializer`: guardará tableros/estado serializable (HU-5).
- Más adelante, cuando exista el modelo de Estudiante 1, se creará un repositorio de partida (por ejemplo `GameSaveRepository`) que **use** estas dos piezas sin mezclarse con las reglas del juego.

### Verificación sugerida
- Crear un `main` temporal o una prueba JUnit que: (1) guarde un texto, (2) lo lea y compare, (3) lo actualice, (4) lo borre, (5) confirme que ya no existe.
- Probar también el caso de error: leer un archivo que no existe y verificar que se lanza `PersistenceException`.

---

## 2026-05-15 — Serialización de objetos (archivos serializables) (Estudiante 3)

### Contexto
El enunciado/HU-5 exige guardar el **estado completo del tablero** de forma **serializable** para recuperarlo al reabrir el juego. El modelo (`Board`, `Ship`, etc.) aún no existe, así que se crea un componente genérico que pueda serializar cualquier objeto que implemente `Serializable`.

### Conceptos

#### 1. ¿Qué es la serialización en Java?
Es convertir un objeto (y todo su grafo de objetos internos) en una secuencia de bytes para guardarlo en un archivo, y luego reconstruirlo (**deserialización**).
- Clases clave: `ObjectOutputStream` (escribe) y `ObjectInputStream` (lee).
- La clase a guardar debe implementar `java.io.Serializable` (interfaz marcadora: no tiene métodos, solo "autoriza" la serialización).
- Si algún campo interno no es serializable, lanzará `NotSerializableException` (subclase de `IOException`).

#### 2. Try-with-resources
```java
try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(path))) {
    oos.writeObject(object);
}
```
El recurso se cierra automáticamente al salir del bloque (incluso si hay error). Evita fugas de archivos abiertos. Funciona con cualquier clase que implemente `AutoCloseable`.

#### 3. Genéricos + contrato `Serializable`
- `save(String path, Serializable object)`: obliga en compilación a pasar algo serializable.
- `<T extends Serializable> T load(String path, Class<T> type)`: el llamador indica la clase esperada y se valida con `type.cast(...)`.

#### 4. Excepciones en este caso
- `IOException` (marcada): fallo de disco/flujo.
- `ClassNotFoundException` (marcada): al deserializar, la clase del objeto no existe en el classpath (puede pasar si cambia el código).
- Ambas se envuelven en `PersistenceException` (propia/marcada), manteniendo el `cause`.
- `IllegalArgumentException` (no marcada): ruta/objeto/tipo nulo.

#### 5. Decisión de diseño (SRP/DIP)
- `ObjectStore` (interfaz) separa el contrato de la implementación `FileObjectStore`.
- Es genérico: no depende de `Board`. Cuando Estudiante 1 cree el modelo, solo debe marcar las clases como `implements Serializable` y este componente ya servirá.
- **Acuerdo a coordinar con Estudiante 1:** las clases del dominio que se vayan a persistir (`Board`, `Ship`, `Cell`, enums, estado de partida) deben implementar `Serializable` y declarar un `serialVersionUID`.

### Aplicación en el proyecto
- `ObjectStore`/`FileObjectStore`: guardará los tableros/estado de partida (serializable), cumpliendo HU-5.
- `TextFileStore`/`FileTextStore`: guarda nickname y barcos hundidos (plano), cumpliendo HU-5.

### Verificación sugerida
- Crear una clase de prueba simple que implemente `Serializable` (por ejemplo un pequeño DTO con nombre y número).
- Probar guardar -> cargar -> comparar campos.
- Probar cargar archivo inexistente -> `PersistenceException`.
- Probar cargar con tipo incorrecto -> `PersistenceException`.

---

## 2026-12-16 — Dominio: `record`, `enum` y validación en el constructor (Estudiante 1)

### Contexto
Primer paso del módulo de dominio: las piezas más básicas del tablero (coordenadas y tipos de barco). Ubicación: `domain/`.

### Conceptos

#### 1. `record` (inmutable)
`record Coordinate(int row, int col)` genera automáticamente campos `final`, constructor, getters (`row()`, `col()`), `equals`, `hashCode` y `toString`. Dos coordenadas con los mismos valores son iguales, lo que permite usarlas en `Set` o `Map` para saber si ya se disparó en una casilla.

#### 2. Constructor compacto para validar
```java
public Coordinate {
    if (row < 0 || row >= BOARD_SIZE || ...) throw new IllegalArgumentException(...);
}
```
La validación ocurre antes de que el objeto exista. Así, ninguna parte del código puede tener una `Coordinate` fuera del tablero.

#### 3. `enum` con datos
`ShipType` define un conjunto cerrado de constantes (`CARRIER(4)`, `SUBMARINE(3)`, `DESTROYER(2)`, `FRIGATE(1)`). El tamaño de cada barco vive en el enum, así que la regla del enunciado está en un solo lugar.

#### 4. Excepción no marcada
`IllegalArgumentException` (no marcada) se usa porque una coordenada fuera de rango es un error de uso del programador, no un fallo esperable del entorno. Esto contrasta con `PersistenceException` (marcada), usada para fallos de disco.

#### 5. `Serializable` en un record
`Coordinate` implementa `Serializable` porque `Board` y su estado se guardarán con `FileObjectStore`. Se declara `serialVersionUID` para mantener la compatibilidad de los archivos guardados.

### Aplicación en el proyecto
- `domain/Coordinate.java`: casilla del tablero (base para `Board` y para los disparos).
- `domain/ShipType.java`: tipos y tamaños de barco (base para `Ship` y `Fleet`).
- Pruebas: `CoordinateTest` y `ShipTypeTest` en `src/test/.../domain/`.

### Verificación
- `CoordinateTest`: creación válida, igualdad por valor, fila 10 y columna -1 lanzan excepción.
- `ShipTypeTest`: los tamaños coinciden con el enunciado (4, 3, 2, 1).
- Ejecutado con `.\mvnw.cmd test -Dtest="CoordinateTest,ShipTypeTest"`.

---

## 2026-12-16 — Dominio: estado de un barco, copia defensiva y método de fábrica (Estudiante 1)

### Contexto
Paso 1 del dominio: `Orientation`, `ShotResult` y `Ship`. `Ship` es la primera clase con estado mutable (las casillas tocadas) dentro del modelo.

### Conceptos

#### 1. Enums de dominio
`Orientation` (HORIZONTAL/VERTICAL) y `ShotResult` (WATER/HIT/SUNK) reemplazan cadenas como `"agua"`. El compilador verifica los valores y `switch` sobre ellos es seguro.

#### 2. `List` vs `Set`
- `List<Coordinate> cells`: el orden representa la forma del barco y el total de casillas.
- `Set<Coordinate> hits`: no admite duplicados, así que repetir un impacto en la misma casilla no cuenta dos veces.

#### 3. Copia defensiva con `List.copyOf`
Si `Ship` guardara la lista recibida, quien la pasó podría modificarla después y romper el barco. `List.copyOf` copia la lista y la vuelve inmutable (Java 10+).

#### 4. Método de fábrica estático
`Ship.create(type, start, orientation)` calcula las casillas a partir de una casilla inicial. Así el resto del código no necesita conocer la aritmética de las casillas. Los límites del tablero los valida `Coordinate`, así que no se repiten las validaciones aquí.

#### 5. Estado derivado
`isSunk()` compara `hits.size()` con `cells.size()`. No guarda un booleano aparte, lo que evita que el estado se desincronice.

### Aplicación en el proyecto
- `domain/Orientation.java`, `domain/ShotResult.java`, `domain/Ship.java`.
- Pruebas: `ShipTest` (8 casos: horizontal, vertical, fuera de tablero, cantidad incorrecta de casillas, hundimiento, impacto repetido, fragata, impacto fuera del barco).

### Verificación
- `.\mvnw.cmd test -Dtest="CoordinateTest,ShipTypeTest,ShipTest"`: 13 pruebas, 0 fallos (BUILD SUCCESS).

---

## 2026-12-16 — Dominio: `Board`, excepciones marcadas y no marcadas, y `Map`/`Set` (Estudiante 1)

### Contexto
Paso 2 del dominio: el tablero que coloca barcos, recibe disparos y detecta la victoria. Es el núcleo de HU-1, HU-2 y HU-4.

### Conceptos

#### 1. `Map` para búsqueda por casilla
`Map<Coordinate, Ship> occupiedCells` responde "¿qué barco hay en (r, c)?" en tiempo constante. Como `Coordinate` es un `record`, sus `equals`/`hashCode` permiten usarla como clave.

#### 2. `Set` para disparos repetidos
`Set<Coordinate> shots` detecta en tiempo constante si ya se disparó en una casilla.

#### 3. Excepción marcada vs. no marcada en el mismo dominio
- `InvalidPlacementException extends Exception` (marcada): colocar un barco mal es un evento normal del jugador (arrastra fuera del tablero). El compilador obliga a manejarla, así que la interfaz no puede olvidarla.
- `InvalidShotException extends RuntimeException` (no marcada): disparar dos veces en la misma casilla es un error que la interfaz debe impedir antes. No hay que forzar a cada llamada a manejarla.

#### 4. Traducir excepciones entre capas
`placeShip(type, start, orientation)` captura `IllegalArgumentException` de `Ship.create` y la relanza como `InvalidPlacementException`, conservando la causa con `cause`. Así el llamador habla el idioma del dominio, no el de los detalles internos.

#### 5. Inyección del generador aleatorio
`placeRandomly(Random random)` recibe el `Random` desde afuera. Con `new Random(42)` la prueba es reproducible; en el juego real se pasa un `Random` normal.

#### 6. Sin `break` en el reintento
`placeRandomly` usa un `while` que reintenta hasta encontrar una posición válida. El `catch` vacío está justificado con un comentario porque el fallo es esperado, no un error.

### Aplicación en el proyecto
- `domain/Board.java`: colocación, disparos, victoria y colocación aleatoria.
- `domain/exception/InvalidPlacementException.java` (marcada) y `InvalidShotException.java` (no marcada).
- `BoardTest`: 9 casos (colocación, superposición, fuera del tablero, agua, tocado, hundido, disparo repetido, victoria, colocación aleatoria de 10 barcos y 20 casillas).

### Verificación
- `.\mvnw.cmd test`: 33 pruebas, 0 fallos (BUILD SUCCESS).

---

## 2026-12-16 — Patrón Strategy: elegir disparos de la máquina (Estudiante 1)

### Contexto
La máquina necesita una forma de elegir casillas. Si esa lógica vive dentro de `Game`, cambiar la forma de jugar obliga a modificar `Game`. Strategy separa "qué hace la máquina" de "cómo se elige la casilla".

### Conceptos

#### 1. Patrón Strategy (comportamiento)
- Una **interfaz** (`ShotStrategy`) define el contrato: `nextShot(Board target)`.
- Cada **implementación** es una forma distinta de elegir: `RandomShotStrategy` hoy; mañana podría existir una que dispare alrededor de un tocado.
- Quien usa la estrategia (`Game`, más adelante) depende de la interfaz, no de la implementación.

#### 2. Principios SOLID que lo respaldan
- **Abierto/cerrado (O):** se agregan estrategias nuevas sin modificar el código que las usa.
- **Inversión de dependencias (D):** `Game` dependerá de `ShotStrategy`, lo que permite probarlo con una estrategia predecible.
- **Trade-off:** más clases e indirección. Para un juego pequeño puede parecer excesivo, pero el enunciado exige un patrón de diseño, y este es un caso natural.

#### 3. Inyección del `Random`
`RandomShotStrategy` recibe el `Random` por constructor. Con una semilla fija (`new Random(7)`) las pruebas son reproducibles.

#### 4. Lista de disponibles
`nextShot` construye la lista de casillas no disparadas y elige una al azar. Es simple y correcto: en el peor caso recorre 100 casillas. La alternativa (probar coordenadas al azar hasta acertar una libre) puede tardar mucho cuando el tablero está casi lleno.

### Aplicación en el proyecto
- `domain/ShotStrategy.java` (interfaz) y `domain/RandomShotStrategy.java` (implementación).
- Se usará en `Game` para el turno de la máquina (HU-4).
- `RandomShotStrategyTest`: casilla no disparada, sin repeticiones en 100 disparos, y excepción cuando no quedan casillas.

### Verificación
- `.\mvnw.cmd test`: 36 pruebas, 0 fallos (BUILD SUCCESS).

---

## 2026-12-16 — `Game`: estado explícito, turnos y reglas de victoria (Estudiante 1)

### Contexto
`Game` coordina dos tableros, el turno y el resultado de la partida. Usa `ShotStrategy` para los disparos de la máquina.

### Conceptos

#### 1. Estado explícito con `enum`
`Turn` (PLAYER/MACHINE) y `GameStatus` (IN_PROGRESS/PLAYER_WON/MACHINE_WON) reemplazan booleanos sueltos. Cada método pregunta directamente por el estado y el código se lee como las reglas del enunciado.

#### 2. Guardas al inicio de cada método
`ensureInProgress()` y las comprobaciones de turno van al principio. Si la precondición falla, se lanza `IllegalStateException` (no marcada) antes de cambiar nada. Así una llamada inválida no deja la partida a medio actualizar.

#### 3. Orden de comprobaciones
En `playerShoot` la victoria se revisa antes que el cambio de turno. Un disparo que hunde la última flota termina la partida y no pasa turno.

#### 4. Bucle `do-while` para la jugada de la máquina
`playMachineTurn` dispara mientras el resultado no sea agua. El `do-while` garantiza al menos un disparo. El `return` temprano sale del bucle cuando la máquina gana.

#### 5. Inyección de dependencias en `Game`
`Game` recibe `ShotStrategy` por constructor (DIP). En las pruebas se pasa una lambda (`target -> new Coordinate(0, 0)`), porque `ShotStrategy` es una interfaz con un solo método.

#### 6. Nota de diseño: `Game` no es `Serializable`
`RandomShotStrategy` contiene un `Random`, que no es serializable. Si más adelante el juego debe guardarse completo, hay que decidir cómo guardar la estrategia (por ejemplo, guardar solo los tableros y recrear la estrategia al cargar).

### Aplicación en el proyecto
- `domain/Game.java`, `domain/Turn.java`, `domain/GameStatus.java`.
- `GameTest`: 7 casos (agua pasa turno, tocado mantiene turno, disparo fuera de turno, victoria del jugador, fin de turno de la máquina en agua, victoria de la máquina, turno de máquina fuera de turno).

### Verificación
- `.\mvnw.cmd test`: 43 pruebas, 0 fallos (BUILD SUCCESS).
