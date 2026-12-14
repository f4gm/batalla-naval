# agents.md — Guía del proyecto Batalla Naval (FPOE Mini Proyecto 4)

> Este documento es la **fuente de verdad** del proyecto: contiene el plan de desarrollo,
> las reglas de colaboración con OpenCode y los criterios de aceptación del enunciado.

## Descripción del proyecto

En este mini proyecto se desarrollará el juego llamado **“Batalla Naval”**, el cual es un juego de estrategia donde dos jugadores (humano y máquina) compiten por hundir la flota del oponente. Cada jugador coloca sus barcos en un tablero de coordenadas y luego intenta adivinar la ubicación de los barcos del oponente para hundirlos.

Teniendo en cuenta que se jugará contra la máquina, el juego tendrá **2 tableros de 10 × 10**:

- **Tablero de posición:** representa el territorio del jugador humano. En él se distribuye su flota antes de comenzar la partida y solo será de observación. Verá la posición de sus barcos y los disparos de su oponente en su territorio, pero no podrá realizar ningún cambio ni disparo en él.
- **Tablero principal:** representa el territorio del jugador máquina, donde tiene desplegada su flota. Será aquí donde se desarrollen los movimientos (disparos) del jugador humano tratando de hundir los barcos enemigos. Este tablero aparecerá en la pantalla del jugador una vez comience la partida y en él quedarán registrados todos sus movimientos, reflejando tanto los disparos al agua como los barcos tocados y hundidos en tiempo real.

### Flota de barcos

Cada jugador tiene una flota de 10 barcos de diferente tamaño, ubicados de manera horizontal o vertical, por lo que cada uno ocupará un número determinado de casillas en el tablero, distribuidos de la siguiente manera:

- **1 portaaviones:** ocupa 4 casillas.
- **2 submarinos:** ocupan 3 casillas cada uno.
- **3 destructores:** ocupan 2 casillas cada uno.
- **4 fragatas:** ocupan 1 casilla cada uno.

### Terminología y movimientos

- **Agua:** cuando se dispara sobre una casilla donde no está colocado ningún barco enemigo. En el tablero principal del jugador aparecerá una X. Pasa el turno a su oponente.
- **Tocado:** cuando se dispara en una casilla en la que está ubicado un barco enemigo que ocupa 2 o más casillas, se destruirá solo una parte del barco. En el tablero del jugador aparecerá esa parte del barco con una marca indicativa de que ha sido tocado. El jugador vuelve a disparar.
- **Hundido:** si se dispara en una casilla en la que está ubicado una fragata (1 casilla) u otro barco con el resto de las casillas tocadas, el barco se hundirá, es decir, se ha eliminado ese barco del juego. Aparecerá en el tablero principal del jugador, el barco completo con la marca indicativa de que ha sido hundido. El jugador puede volver a disparar, siempre y cuando no haya hundido toda la flota de su enemigo, en cuyo caso habrá ganado.

### Emulación del computador

Para este juego, se debe emular el juego del computador (quien será el oponente). Para ello, se podrán aleatoriamente los barcos en el tablero del territorio, siguiendo las reglas y se selecciona al azar cada casilla de tiro.

El enunciado incluye una imagen de ejemplo de un escenario de juego desde la vista del jugador humano. En ella se muestran el **tablero de posición** y el **tablero principal**, junto con las marcas de agua, tocado y hundido.

Para efectos de verificar que la jugabilidad esté correcta se debe proveer una opción que permita visualizar el tablero de posición del oponente (computador).

## Objetivo general

Desarrollar el juego **“Batalla Naval”**, implementando una versión digital donde un jugador humano compite contra una máquina. El proyecto debe incluir una interfaz gráfica intuitiva y atractiva, con dos tableros de juego: uno para la posición de los barcos del jugador humano y otro para los ataques al territorio del jugador máquina.

## Objetivos específicos

- Crear una interfaz gráfica de usuario intuitiva con aspectos básicos de UX y UI.
- Emplear la arquitectura Modelo-Vista-Controlador en el código fuente.
- Documentar el código fuente usando Javadoc.
- Implementar una estructura de datos (Pilas, Colas, Listas, Tablas).
- Gestionar el proyecto por medio de git y alojarlo en GitHub (se deben evidenciar ramas por cada estudiante, commits y Pull Request en GitHub).
- Implementar excepciones de Java marcadas, no marcadas y propias.
- Implementar archivos planos (nickname y cantidad de barcos hundidos) y serializables (tableros).
- Implementar figuras 2D para los barcos y elementos del juego (agua, tocado y hundido).
- Implementa un patrón de diseño creacional, estructural y de comportamiento (diferente a MVC y Singleton).

## Entregables

- Crear una interfaz gráfica de usuario intuitiva con aspectos básicos de UX y UI.
- Emplear la arquitectura Modelo-Vista-Controlador en el código fuente.
- Documentar el código fuente usando Javadoc.
- Gestionar el proyecto por medio de git y alojarlo en GitHub.
- Implementar excepciones de Java marcadas, no marcadas y propias.
- Implementar dos hilos.
- Implementar tres clases de pruebas unitarias.

## Stack tecnológico

Tecnologías y herramientas para desarrollar la Batalla Naval:

- Java
- JavaFX
- Scene Builder
- IntelliJ IDEA
- Git y GitHub

## Condiciones no negociables:

- No se aceptarán entregas de proyectos individuales.
- No se aceptarán entregas después de la fecha acordada de entrega.
- La sustentación consiste en realizar un cambio al proyecto y contestar las preguntas realizadas por el profesor sobre el código fuente del proyecto. El cambio a realizar será asignado el día de la sustentación.
- La sustentación se realiza en los computadores de la sala de cómputo asignada para el curso, no en los computadores personales.
- Si el estudiante no realiza la sustentación, la nota del proyecto será 0 (cero).
- Si la sustentación no es válida, es decir, el estudiante no logra comprobar que realizó el proyecto, se disminuirá 1.0 en la nota del proyecto por cada uno de los siguientes ítems:
  - No realiza el cambio dentro del tiempo establecido para la sustentación. Serán 30 min.
  - No responde las preguntas del profesor sobre el código fuente.
  - Se evidencia copia de código fuente de otros proyectos.
  - Se evidencia copia de código fuente generado por la IA sin saber qué hace.

## Historias de usuario

A continuación, se presentan las funcionalidades del mini proyecto.

### HU-1. Colocación de barcos

**Como jugador humano**, quiero poder colocar mis barcos en el tablero de posición para establecer mi flota antes de comenzar la partida.

**Criterios de aceptación:**

- El jugador puede seleccionar y arrastrar barcos en el tablero de posición.
- Los barcos pueden ser colocados horizontal o verticalmente.
- El sistema debe validar que los barcos no se superpongan ni salgan del tablero.
- Después de iniciado el juego los barcos no pueden ser movidos ni modificados.

**Definición de hecho:**

- Todos los barcos están colocados correctamente en el tablero de posición sin superposiciones ni errores de ubicación.
- Los barcos son visibles en la interfaz, y el tablero refleja con precisión la disposición de la flota del jugador.

### HU-2. Realización de disparos

**Como jugador humano**, quiero poder disparar en el tablero principal del oponente (máquina) para intentar hundir los barcos enemigos.

**Criterios de aceptación:**

- El jugador puede seleccionar una celda en el tablero principal para disparar.
- El sistema indica si el disparo es agua, tocado o hundido.
- Los resultados de los disparos se muestran en el tablero en tiempo real.
- El turno del jugador termina si el disparo es agua; si es tocado o hundido, puede seguir disparando.

**Definición de hecho:**

- Los disparos se registran correctamente en el tablero principal con las marcas adecuadas (X para agua, indicador de tocado y símbolo de hundido).
- El sistema maneja correctamente el cambio de turnos según los resultados de los disparos.

### HU-3. Visualización del tablero de posición del oponente

**Como profesor**, quiero poder visualizar el tablero de posición del oponente (máquina) para verificar que la colocación de los barcos y la jugabilidad sean correctas.

**Criterios de aceptación:**

- Existe una opción o función que permita mostrar el tablero de posición del oponente.
- La visualización debe ser clara y mostrar la disposición de la flota del oponente.
- Esta opción debe estar disponible únicamente para fines de verificación y no durante el juego normal (es decir, la opción está disponible solo antes de iniciar el juego).

**Definición de hecho:**

- El tablero de posición del oponente se muestra correctamente con todos los barcos ubicados.
- La interfaz refleja con precisión la disposición de la flota del oponente.

### HU-4. Implementación de la inteligencia artificial de la máquina

**Como jugador humano**, quiero enfrentarme a una máquina que juegue de manera autónoma para poder disfrutar de una partida de Batalla Naval en solitario.

**Criterios de aceptación:**

- La máquina coloca sus barcos aleatoriamente siguiendo las reglas del juego.
- La máquina selecciona casillas de disparo de manera aleatoria durante su turno.
- La máquina responde adecuadamente a los disparos del jugador humano, indicando agua, tocado o hundido.

**Definición de hecho:**

- La máquina coloca correctamente sus barcos sin superposiciones y dentro del tablero.
- Los disparos de la máquina se realizan y se registran de manera coherente con las reglas del juego.

### HU-5. Guardado automático del juego

**Como jugador**, quiero que cada vez que se realice una jugada (por parte del jugador o de la máquina) el estado del juego se guarde automáticamente, para que al volver a ingresar pueda continuar exactamente desde donde me encontraba, sin perder progreso.

**Criterios de aceptación:**

- El sistema guarda automáticamente el estado del juego tras cada jugada, ya sea realizada por el jugador o por la máquina.
- El estado guardado incluye:
  - **Tablero:** el estado completo del tablero actual, serializado para facilitar su recuperación.
  - **Jugador:** nickname del jugador y cantidad de barcos hundidos.
  - **Máquina:** estado del tablero de la máquina, si aplica.
- Los archivos de guardado deben cumplir con los siguientes requisitos:
  - **Archivos serializables:** para el estado del tablero, de modo que pueda recuperarse fácilmente al reanudar el juego.
  - **Archivos planos:** para almacenar información como el nickname del jugador y el estado de los barcos hundidos.

**Definición de hecho:**

- Se valida que, al cerrar y reabrir el juego, este continúa desde el estado exacto en que se encontraba, sin pérdida de datos.
- Se verifica que los archivos generados contienen la información mencionada (tablero serializado, nickname y barcos hundidos).

### HU-6. Inicio del juego

**Como jugador**, quiero seleccionar si deseo cargar el último juego o iniciar uno nuevo en cualquier momento, para tener la posibilidad de iniciar un nuevo juego o continuar con el estado de la última ejecución del juego.

**Criterios de aceptación:**

- Al volver a iniciar sesión, el sistema debe consultar al usuario si desea cargar el archivo de guardado más reciente o iniciar un nuevo juego. Si el usuario desea iniciar un juego nuevo, se debe iniciar el juego desde la colocación de los barcos. En caso contrario, debe continuar en el último juego guardado y restaurar el estado exacto en el que se encontraba el jugador.
- Verificar que si el estado del último juego guardado ya terminó debe iniciar uno nuevo.

**Definición de hecho:**

- Se valida que al cerrar y reabrir el juego, se consulta al usuario si desea continuar desde el estado exacto en que se encontraba, sin pérdida de datos, o iniciar un nuevo juego.
- Se verifica que si el estado del último juego guardado ya terminó debe iniciar uno nuevo.

## 📜 Reglas de Trabajo para la IA (OpenCode Prompt Rules)

1. **Modo Tutorial:**
   - OpenCode actúa como un **video tutorial interactivo**: explica qué hay que hacer, cómo se hace, por qué se hace de esa manera y sugiere el código a escribir.
   - Explica la teoría/diseño de cada paso antes de pedir que se implemente.

2. **El código lo escribe el desarrollador:**
   - OpenCode **NO debe escribir archivos ni código por su cuenta**. Solo sugiere qué código escribir, cómo y por qué.
   - El desarrollador debe escribir el código, no dejar que la IA lo escriba todo. OpenCode solo escribe código si el desarrollador lo pide **explícitamente**.
   - **Excepción acordada:** OpenCode sí puede crear/editar por su cuenta los archivos de **documentación y seguimiento del proyecto** (`agents.md`, `progress.md`, `training.md`, `README.md`). El código fuente del juego (`.java`, `.fxml`, `.css`, `pom.xml`) sigue escribiéndolo el desarrollador.

3. **Guía paso a paso:**
   - El desarrollo avanza de forma incremental, un paso a la vez.
   - En cada paso: explicar el concepto → sugerir el código → esperar a que el desarrollador lo escriba → revisarlo y dar el siguiente paso.

4. **Enseñanza de conceptos (Clean Architecture y SOLID):**
   - Al introducir un concepto de **Clean Architecture** o **SOLID** (por ejemplo: puertos y adaptadores, Dependency Inversion, Single Responsibility, separación de capas), explicar la teoría del concepto y su justificación en el contexto del proyecto antes de sugerir el código.
   - Vincular cada decisión de diseño con el principio que la respalda (qué problema resuelve, qué trade-off implica).

5. **Técnica "try and verify" (practicar y verificar):**
   - Para conceptos nuevos o para afianzar el aprendizaje, considerar usar la técnica **"try and verify"**: proponer que el desarrollador intente implementar por su cuenta (con orientación de alto nivel, sin dar el código completo) y luego verificar/depurar el resultado juntos.
   - Aplicarla cuando el concepto es clave para el proyecto (ej.: un caso de uso, un adaptador, un middleware) y el desarrollador ya tiene los cimientos para intentarlo.

6. **Bitácora de aprendizaje (`training.md`):**
   - Todas las explicaciones, lecciones y conceptos enseñados deben quedar registrados en `/training.md` (raíz del proyecto) para que el desarrollador pueda consultarlos después.
   - Al final de cada paso donde se haya enseñado un concepto, agregar una entrada en `training.md` con: fecha, concepto, explicación resumida y referencia al archivo/decisión del proyecto donde se aplica.

> Las lecciones impartidas se registran en **`training.md`**.
