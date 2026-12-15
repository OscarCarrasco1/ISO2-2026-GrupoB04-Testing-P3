# ISO2-2026-GrupoB04-Testing-P3 — Recomendador de riego

Problema 3 (ET.02.04) del segundo trabajo de Ingeniería del Software II.

| Paso | Qué se hace | Pareja |
|---|---|---|
| Paso 1 | Implementación del programa (este repositorio, rama `develop`) | Alberto y Álvaro |
| Paso 2 | Diseño de los casos de prueba (ejercicio teórico) | Óscar y Carla |
| Paso 3 | Implementación de las pruebas en JUnit (rama `hotfix`) | Héctor y Pablo |

## Cómo compilar y ejecutar

```bash
mvn clean package
java -jar target/ISO2-2026-GrupoB04-Testing-P3-1.0.0.jar
```

`mvn test` ejecuta las pruebas con Surefire y genera el informe de Jacoco en `target/site/jacoco/index.html`. `mvn surefire-report:report` genera el informe HTML de Surefire. El proyecto usa Java 17 y JUnit 5, y las pruebas están en `src/test/java` (292 tests, sin fallos). Los informes generados se guardan en la carpeta `informes`.

## Estructura

```
src/main/java/es/uclm/esi/iso2/riego
├── Main.java                     punto de entrada
├── dominio
│   ├── LecturaSensores.java      datos de entrada, validados en el constructor
│   ├── Recomendacion.java        enum con las recomendaciones posibles
│   ├── IRecomendadorRiego.java   interfaz de la lógica de negocio
│   └── RecomendadorRiego.java    reglas de negocio (método a probar: recomendar)
├── excepciones
│   ├── LecturaInvalidaException.java        excepción base (comprobada)
│   ├── HumedadInvalidaException.java
│   ├── TemperaturaInvalidaException.java
│   └── HoraInvalidaException.java
└── ui
    ├── IConsola.java             interfaz de entrada/salida
    ├── Consola.java              teclado y pantalla (flujos inyectables)
    ├── LectorDatos.java          texto → tipos del dominio, con excepciones
    └── ControladorRiego.java     une la consola con el dominio
```

El dominio no conoce la interfaz de usuario. `ControladorRiego` depende de las interfaces `IConsola` e `IRecomendadorRiego` (inversión de dependencias), así que en las pruebas se pueden usar dobles. `Consola` acepta cualquier `InputStream`/`PrintStream`.

## Métodos de interés para las pruebas

- `RecomendadorRiego.recomendar(LecturaSensores)`: contiene todas las reglas de negocio.
- `RecomendadorRiego.esFranjaInsolacion(LocalTime)`: indica si la hora está en la franja de 12:00 a 16:00.
- El constructor y los setters de `LecturaSensores` validan los rangos.
- `LectorDatos.leerDecimal`, `leerSiNo` y `leerHora` convierten la entrada de texto.

## Variables de entrada y rangos válidos

| Variable | Tipo | Rango válido | Si no es válido |
|---|---|---|---|
| humedad del suelo (%) | `double` | [0, 100] | `HumedadInvalidaException` (también si es NaN) |
| temperatura (ºC) | `double` | [-50, 60] | `TemperaturaInvalidaException` (también si es NaN) |
| previsión de lluvia en 24 h | `boolean` | true / false | — |
| hora | `LocalTime` | cualquier hora no nula | `HoraInvalidaException` si es nula o tiene mal formato |

`recomendar(null)` lanza `IllegalArgumentException`.

## Reglas implementadas y orden de prioridad

El método evalúa las reglas en este orden y devuelve la primera que se cumple:

| # | Condición | Resultado |
|---|---|---|
| 1 | humedad > 60 **y** temperatura < 5 | `DRENAJE_EMERGENCIA` |
| 2 | lluvia **y** humedad < 40 | `NO_REGAR` |
| 3 | hora en [12:00, 16:00] **y** humedad < 10 | `RIEGO_CRITICO` |
| 4a | humedad < 20 **y** temperatura > 25 (sin lluvia, garantizado por la regla 2) | `RIEGO_INTENSO`* |
| 4b | 20 ≤ humedad ≤ 40 **y** temperatura > 25 **y** sin lluvia | `RIEGO_LIGERO`* |
| 5 | *si el resultado de 4 es un riego **y** la hora está en [12:00, 16:00] | `POSPONER_RIEGO` |
| 6 | ninguna de las anteriores | `SIN_ACCION` |

## Decisiones de diseño (ambigüedades del enunciado)

1. **Validación en el constructor.** `LecturaSensores` valida sus datos al crearse usando sus setters, así que el dominio nunca trabaja con valores imposibles. Los rangos físicos son humedad de 0 a 100 % y temperatura de -50 a 60 ºC.
2. **El Drenaje de Emergencia tiene la máxima prioridad.** Es una medida de seguridad contra la congelación y no es un riego, así que no se pospone en la franja de insolación.
3. **La lluvia manda sobre el Riego Crítico.** Si hay previsión de lluvia y la humedad es menor que 40 %, el resultado es `NO_REGAR` aunque la humedad sea menor que 10 % en la franja de insolación, porque se da por hecho que la lluvia aportará el agua. Interpretamos "lluvia inminente" igual que "previsión de lluvia en las próximas 24 horas", ya que solo hay un dato de lluvia.
4. **Riego Crítico solo en la franja de insolación.** El enunciado lo define como la excepción a posponer el riego entre las 12:00 y las 16:00. Fuera de la franja, una humedad menor que 10 % sigue las reglas normales: Riego Intenso si hace más de 25 ºC.
5. **La franja de 12:00 a 16:00 incluye los dos extremos.** A las 12:00 y a las 16:00 se considera insolación; a las 16:01 ya no.
6. **"Entre 20 % y 40 %" incluye los dos extremos** para el Riego Ligero. Así no quedan huecos con el Riego Intenso (< 20) ni con No Regar (< 40).
7. **Comparaciones estrictas** donde el enunciado dice "inferior", "superior" o "por debajo": humedad < 20, < 40, < 10 y > 60; temperatura > 25 y < 5.
8. **Posponer.** En la franja de insolación, si las reglas normales dan Riego Intenso o Ligero, se devuelve `POSPONER_RIEGO`.
9. **Sin acción.** Si no se cumple ninguna regla (por ejemplo, humedad 50 % y 20 ºC), se devuelve `SIN_ACCION`. También ocurre con humedad 40 % y lluvia, porque No Regar exige humedad < 40 y Riego Ligero exige que no llueva.
10. **Sin condiciones redundantes.** En Riego Intenso no se comprueba `!lluvia` porque la regla 2 ya lo garantiza. Con esa comprobación habría una condición que nunca puede ser falsa y no se podría alcanzar MC/DC.
11. **Interfaz de usuario.** La humedad y la temperatura admiten coma o punto decimal, la lluvia admite S/SI/SÍ/N/NO y la hora se escribe en formato H:mm o HH:mm. Si un dato es incorrecto, se muestra el error y se pregunta si se quiere otra lectura. Una respuesta distinta de S/N termina el programa.
