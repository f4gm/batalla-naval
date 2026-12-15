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
