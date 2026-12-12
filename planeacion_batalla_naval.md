# Planeación del proyecto: Batalla Naval

## 1. Objetivo y alcance

Desarrollar en Java y JavaFX una versión de **Batalla Naval para un jugador contra la máquina**, siguiendo MVC y los requisitos del enunciado del Miniproyecto #4 de Fundamentos de Programación Orientada a Eventos.

El juego debe incluir:

- Dos tableros de 10 × 10: tablero de posición del jugador humano y tablero principal para disparar al territorio de la máquina.
- Una flota por jugador: 1 portaaviones de 4 casillas, 2 submarinos de 3, 3 destructores de 2 y 4 fragatas de 1.
- Barcos horizontales o verticales, sin superposición y dentro de los límites del tablero.
- Resultados de disparo: agua, tocado y hundido. Un disparo al agua cede el turno; un disparo tocado o hundido permite continuar, salvo que termine la partida.
- Colocación aleatoria de la flota de la máquina y disparos aleatorios de esta.
- Visualización de verificación del tablero de la máquina antes de iniciar la partida.
- Guardado automático después de cada jugada y opción de continuar la última partida o iniciar una nueva.
- Interfaz gráfica, arquitectura MVC, Javadoc, estructuras de datos, excepciones, archivos planos y serialización, figuras 2D y patrones de diseño.

## 2. Organización del equipo

La distribución propuesta busca que cada integrante pueda avanzar en un módulo con pocas dependencias. Para reducir conflictos, se acuerdan primero las interfaces entre módulos y se integran mediante ramas y Pull Requests.

| Integrante | Responsabilidad principal | Entregables |
|---|---|---|
| **Estudiante 1 — Dominio y reglas** | Modelo del juego, tableros, barcos, validaciones y resolución de disparos. | Clases del dominio, reglas verificables y pruebas unitarias. |
| **Estudiante 2 — Interfaz gráfica** | Vistas JavaFX, componentes visuales, interacción y navegación entre pantallas. | Vistas, estilos, figuras 2D y controladores de interfaz. |
| **Estudiante 3 — Máquina y persistencia** | Comportamiento autónomo de la máquina, guardado/carga y flujo de inicio/continuación. | Lógica de la máquina, repositorio de partidas y pruebas de persistencia. |

**Trabajo compartido:** arquitectura inicial, contrato entre módulos, integración, pruebas de aceptación, revisión de código, documentación final y preparación de la sustentación. La distribución no significa que cada integrante trabaje aislado: todos deben comprender el proyecto completo.

## 3. Etapas y tareas

### Etapa 0. Organización y definición técnica

**Objetivo:** preparar el repositorio y acordar cómo se conectarán los módulos antes de desarrollarlos en paralelo.

| Tarea | Responsable | Dependencias | Resultado |
|---|---|---|---|
| Crear repositorio GitHub, proyecto Java y configuración de JavaFX. | Estudiante 2 | Ninguna | Proyecto base ejecutable. |
| Definir ramas de trabajo, convención de commits y flujo de Pull Request. | Todos | Repositorio creado | Flujo de colaboración acordado. |
| Definir paquetes MVC (`model`, `view`, `controller`) y paquetes auxiliares (`service`, `persistence`, por ejemplo). | Todos | Ninguna | Estructura inicial del proyecto. |
| Acordar el contrato del dominio: dimensiones, coordenadas, estados de casilla, tipos y tamaños de barcos, resultado de disparo y estado de partida. | Estudiantes 1 y 3; Estudiante 2 revisa necesidades de interfaz | Ninguna | Interfaces y enumeraciones documentadas. |
| Definir cómo la vista notificará acciones y cómo recibirá cambios del estado del juego. | Estudiantes 1 y 2 | Contrato del dominio | Contrato controlador-modelo-vista. |
| Elaborar un diagrama sencillo de clases y un flujo general de pantallas/partida. | Todos | Acuerdos anteriores | Diseño inicial compartido. |

**Criterio de salida:** los tres integrantes conocen la estructura, las responsabilidades de cada módulo y las firmas de los métodos que necesitarán para integrarse.

### Etapa 1. Desarrollo independiente de módulos

Esta etapa puede ejecutarse en paralelo una vez acordado el contrato de la etapa 0.

#### 1A. Modelo y reglas del juego — Estudiante 1

- Crear las clases del dominio: `Board`, `Ship`, `Cell` y las enumeraciones necesarias.
- Representar los dos tableros de 10 × 10.
- Definir la flota con las cantidades y tamaños exigidos.
- Implementar validación de ubicación:
  - El barco debe quedar completamente dentro del tablero.
  - No puede superponerse con otro barco.
  - Puede ubicarse horizontal o verticalmente.
- Implementar colocación de barcos en el tablero del jugador.
- Implementar la resolución de disparos:
  - Agua: registrar el disparo y devolver el resultado correspondiente.
  - Tocado: marcar la parte alcanzada y permitir otro disparo.
  - Hundido: detectar cuándo todas las casillas del barco están tocadas y marcar el barco completo.
- Implementar la detección de victoria cuando toda la flota contraria haya sido hundida.
- Incorporar una estructura de datos pertinente (por ejemplo, listas para administrar barcos y una matriz para las casillas).
- Definir excepciones propias para operaciones inválidas, como ubicar un barco fuera del tablero o repetir un disparo, según el diseño acordado.
- Escribir pruebas unitarias de límites, superposición, orientación, disparos, hundimiento y victoria.

**Entregable:** modelo del juego funcional y probado, sin depender de JavaFX.

#### 1B. Interfaz y experiencia de usuario — Estudiante 2

- Diseñar la distribución de las pantallas:
  - Inicio: nickname y decisión de nueva partida o continuar.
  - Preparación: colocación de barcos y opción de visualizar la flota de la máquina.
  - Juego: tablero de posición y tablero principal.
  - Resultado: victoria o derrota y opción de finalizar/iniciar otra partida.
- Construir en Scene Builder o JavaFX los componentes visuales.
- Crear la representación visual de la cuadrícula 10 × 10 con coordenadas A–J y 1–10.
- Crear figuras 2D o componentes visuales para barcos, agua, tocado y hundido.
- Implementar la selección y el arrastre de barcos, así como la orientación horizontal/vertical, dejando la validación definitiva al modelo.
- Implementar la selección de una casilla del tablero principal para disparar.
- Mostrar resultados y actualizar visualmente los tableros en tiempo real.
- Mantener el tablero de posición como solo lectura durante la partida.
- Implementar la opción de ver el tablero de la máquina únicamente antes de iniciar el juego.
- Preparar controladores de interfaz que invoquen servicios/controladores del juego, sin duplicar las reglas del dominio.
- Probar la navegación y la interacción con datos simulados mientras el modelo termina de integrarse.

**Entregable:** interfaz navegable y componentes visuales listos para conectarse al modelo.

#### 1C. Máquina y persistencia — Estudiante 3

- Implementar un servicio para ubicar aleatoriamente la flota de la máquina, respetando límites y evitando superposiciones.
- Implementar la selección aleatoria de casillas de disparo de la máquina, evitando disparar dos veces a la misma casilla.
- Implementar el flujo del turno de la máquina y la comunicación de sus resultados (agua, tocado o hundido) al estado de la partida.
- Diseñar el formato de persistencia y qué información se necesita para reconstruir una partida.
- Implementar serialización de los tableros/estado que corresponda, de acuerdo con el enunciado.
- Implementar archivos planos para el nickname y la cantidad de barcos hundidos, según los requisitos.
- Crear operaciones de guardar y cargar partida.
- Manejar errores de lectura, escritura y archivos inexistentes mediante excepciones apropiadas.
- Probar por separado la colocación aleatoria, los disparos sin repetición y el ciclo guardar/cargar.

**Entregable:** máquina autónoma y módulo de persistencia probados, inicialmente mediante pruebas o datos de ejemplo.

### Etapa 2. Integración de funcionalidades

**Objetivo:** conectar los módulos mediante los contratos definidos, evitando que la lógica del juego quede repartida entre las vistas.

| Tarea | Responsable principal | Apoyo | Dependencias |
|---|---|---|---|
| Conectar la colocación gráfica con las validaciones del modelo. | Estudiante 2 | Estudiante 1 | Etapa 1A y 1B |
| Conectar el botón/acción de disparo con el servicio de reglas. | Estudiante 2 | Estudiante 1 | Etapa 1A y 1B |
| Actualizar los dos tableros según los resultados del disparo. | Estudiante 2 | Estudiantes 1 y 3 | Modelo e interfaz integrados |
| Conectar la generación de flota y disparos de la máquina con el flujo de turnos. | Estudiante 3 | Estudiantes 1 y 2 | Etapa 1A y 1C |
| Implementar la secuencia de turnos: agua cede el turno; tocado/hundido permite continuar, salvo fin de partida. | Estudiante 1 | Estudiantes 2 y 3 | Reglas y servicio de máquina disponibles |
| Conectar la opción de visualizar la flota de la máquina antes de iniciar. | Estudiante 2 | Estudiante 3 | Vista y generación de flota disponibles |
| Conectar el guardado automático después de cada jugada humana y de la máquina. | Estudiante 3 | Estudiantes 1 y 2 | Estado de partida integrado |
| Implementar la decisión de continuar o iniciar una partida nueva al abrir el juego. | Estudiante 3 | Estudiante 2 | Persistencia e interfaz de inicio |
| Verificar que una partida ya terminada no se restaure como partida activa. | Estudiante 3 | Estudiante 1 | Estado de victoria/derrota y carga integrados |

**Criterio de salida:** se puede iniciar una partida, ubicar barcos, jugar contra la máquina, guardar y recuperar el estado sin inconsistencias.

### Etapa 3. Requisitos transversales y calidad

Estas tareas se reparten sin bloquear el desarrollo principal y se completan durante la integración.

| Requisito del enunciado | Responsable principal | Apoyo |
|---|---|---|
| Aplicar y revisar la arquitectura MVC. | Estudiante 1 | Todos |
| Incorporar y justificar una estructura de datos (pilas, colas, listas o tablas). | Estudiante 1 | Estudiante 3 |
| Implementar excepciones marcadas, no marcadas y propias donde tengan sentido. | Estudiante 3 | Estudiante 1 |
| Implementar un patrón creacional, uno estructural y uno de comportamiento, distintos de MVC y Singleton. | Todos: propuesta y revisión conjunta | Cada integrante implementa el patrón que se le asigne |
| Documentar clases y métodos relevantes con Javadoc. | Cada integrante en su módulo | Revisión cruzada |
| Mantener ramas por estudiante, commits identificables y Pull Requests en GitHub. | Todos | Revisión cruzada |
| Revisar nombres, responsabilidades, duplicación y separación entre interfaz y lógica. | Todos | — |

**Importante sobre los patrones:** el enunciado exige un patrón de cada categoría. Conviene elegirlos según una necesidad real del diseño, documentar qué problema resuelve cada uno y señalar dónde se usa. No basta con nombrarlos en la sustentación. La selección definitiva debe acordarse después de revisar la arquitectura.

### Etapa 4. Pruebas de aceptación y correcciones

Ejecutar pruebas integrales usando los criterios de aceptación del enunciado.

| Caso de prueba | Resultado esperado |
|---|---|
| Colocar barcos horizontal y verticalmente. | Se ubican correctamente en el tablero. |
| Intentar ubicar un barco fuera del tablero o sobre otro. | El sistema rechaza la ubicación y conserva el estado válido. |
| Intentar mover barcos después de iniciar. | No se permite modificar la flota. |
| Disparar a una casilla vacía. | Se marca agua y el turno pasa a la máquina. |
| Disparar a un barco de varias casillas. | Se marca tocado y el jugador puede volver a disparar. |
| Completar todos los impactos de un barco. | Se marca el barco completo como hundido y el jugador puede continuar. |
| Hundir toda la flota de la máquina. | Se declara la victoria y termina la partida. |
| Ejecutar el turno de la máquina. | Dispara en una casilla válida no utilizada y el resultado se refleja en el tablero humano. |
| Visualizar el tablero de la máquina antes de iniciar. | Se muestran todos sus barcos; la opción no está disponible durante el juego normal. |
| Cerrar el juego después de una jugada y volver a abrirlo. | Se ofrece continuar y se recupera el estado exacto. |
| Elegir iniciar una partida nueva. | Se comienza desde la colocación de barcos. |
| Cargar un archivo de una partida terminada. | Se inicia una partida nueva, según el enunciado. |
| Revisar los archivos generados. | El estado de los tableros está serializado y el nickname/cantidad de barcos hundidos están en archivos planos. |

Además:
- Probar partidas completas, no solo jugadas aisladas.
- Probar archivos inexistentes, dañados o incompletos.
- Verificar que no se repitan disparos de la máquina.
- Verificar que el guardado ocurra después de ambas clases de jugada.
- Corregir errores de interfaz, estados visuales y mensajes.

**Responsables:** cada integrante corrige los errores de su módulo; todos participan en las pruebas integrales.

### Etapa 5. Cierre y sustentación

- Revisar que el proyecto compile y se ejecute desde un entorno limpio.
- Verificar que el repositorio contenga las ramas de los tres estudiantes, commits y Pull Requests.
- Completar Javadoc y revisar que no existan clases o métodos importantes sin documentación.
- Preparar una explicación de la arquitectura MVC, el flujo de una jugada y la interacción entre módulos.
- Preparar la explicación de las estructuras de datos, excepciones, persistencia y los tres patrones seleccionados.
- Cada integrante debe poder explicar y modificar código de cualquier parte del proyecto, no solamente su módulo.
- Ensayar cambios pequeños bajo tiempo limitado, porque la sustentación exige realizar un cambio asignado por el profesor en 30 minutos y responder preguntas sobre el código.
- Probar la ejecución en un computador distinto al de desarrollo, idealmente con la misma configuración disponible en la sala de cómputo.

## 4. Orden recomendado y dependencias

```text
Etapa 0: acuerdos, repositorio y contratos
                    |
        +-----------+-----------+
        |           |           |
     Etapa 1A    Etapa 1B    Etapa 1C
      Modelo       UI       Máquina/
      y reglas              persistencia
        |           |           |
        +-----------+-----------+
                    |
               Etapa 2
              Integración
                    |
               Etapa 3
        Requisitos transversales
                    |
               Etapa 4
          Pruebas y correcciones
                    |
               Etapa 5
          Cierre y sustentación
```

La interfaz puede construirse con datos simulados mientras se desarrolla el modelo. La máquina y la persistencia también pueden probarse de forma independiente usando el contrato acordado. La dependencia fuerte aparece principalmente al integrar.

## 5. Acuerdos para reducir bloqueos y conflictos

1. **Definir primero las interfaces públicas.** Acordar nombres, parámetros y retornos de métodos antes de que cada estudiante avance. Si una firma cambia, comunicarlo en el equipo y actualizar el contrato.
2. **Separar archivos por módulo.** Evitar que dos personas editen simultáneamente las mismas clases. Los cambios compartidos se coordinan mediante Pull Requests.
3. **No duplicar reglas en la interfaz.** La vista puede validar aspectos de interacción para dar retroalimentación, pero el modelo debe ser la autoridad para aceptar o rechazar ubicaciones y disparos.
4. **Usar datos simulados temporalmente.** La interfaz no necesita esperar al modelo terminado y persistencia puede probarse con estados creados desde pruebas.
5. **Integrar frecuentemente.** Hacer Pull Requests pequeños y ejecutables; no dejar toda la integración para el final.
6. **Revisar el código de los compañeros.** Cada integrante debe revisar al menos un Pull Request de otro integrante y comprender los cambios.
7. **Documentar decisiones.** Mantener un README con instrucciones para ejecutar, estructura de paquetes, decisiones de diseño y formato de guardado.

## 6. Definition of Done general

Una funcionalidad se considera terminada cuando:

- Cumple los criterios de aceptación que le corresponden.
- Está integrada con el módulo que la consume.
- Tiene pruebas apropiadas y no rompe funcionalidades existentes.
- Maneja los errores esperables.
- Está documentada con Javadoc cuando corresponde.
- Fue subida mediante commit y Pull Request revisado.
- El equipo puede explicar cómo funciona y por qué se implementó de esa manera.

## 7. Riesgos que conviene controlar

| Riesgo | Mitigación |
|---|---|
| Los módulos usan representaciones distintas de coordenadas, casillas o estados. | Acordar enumeraciones y contratos en la etapa 0. |
| La lógica de juego termina dentro de los controladores JavaFX. | Mantener reglas en el modelo/servicios y controladores como intermediarios. |
| El guardado no contiene suficiente información para reconstruir la partida. | Definir desde el inicio todos los datos necesarios: ambos tableros, barcos, disparos, turno, nickname, barcos hundidos y estado de partida. |
| La colocación aleatoria entra en ciclos o no logra completar la flota. | Implementar reintentos controlados y pruebas con múltiples ejecuciones. |
| Se deja la integración para el final. | Integrar cada funcionalidad tan pronto estén disponibles sus módulos. |
| Un integrante solo conoce su parte y no puede sustentar el proyecto. | Hacer revisiones cruzadas y sesiones breves donde cada integrante explique módulos ajenos. |

## 8. Observaciones sobre el enunciado

- El enunciado menciona archivos serializables para los tableros y archivos planos para el nickname y la cantidad de barcos hundidos. La planeación conserva esa distinción.
- La historia HU-3 restringe la visualización del tablero de la máquina a antes de iniciar la partida y la plantea para verificación.
- La HU-5 requiere guardar después de cada jugada, tanto humana como de la máquina.
- La HU-6 solicita preguntar al iniciar si se desea continuar o comenzar una partida nueva, y comenzar una nueva si el último estado guardado ya terminó.
- El enunciado no fija fechas ni duración por etapa. Por eso esta planeación organiza el trabajo por dependencias y entregables, sin inventar un calendario. El equipo puede asignar semanas o fechas según la fecha real de entrega.
