# Informe de pruebas — Problema 3 (recomendador de riego)

- **Repositorio:** `ISO2-2026-GrupoB04-Testing-P3`
- **Rama:** `hotfix` (Paso 3)
- **Fecha:** 12/12/2026
- **Pareja:** Héctor Espinosa Navarro, Pablo Pardo Sánchez
- **Diseño de referencia:** `ISO2-2026-GrupoB04-Testing-P3.pdf` (Paso 2, apartados 5 a 9)
- **Entorno:** Maven 3.10.2, JUnit 5.10.2, Surefire 3.2.5, JaCoCo 0.8.16, `maven.compiler.release=17` (JVM del entorno Java 25).

## Comando de verificación

```bash
mvn clean test surefire-report:report-only
```

- Informe JaCoCo: `target/site/jacoco/index.html`
- Informe Surefire: `target/reports/surefire.html`
- XML de Surefire: `target/surefire-reports/`

## Resultado de la ejecución

| Métrica | Valor |
|---|---|
| Tests ejecutados | **292** |
| Fallos | **0** |
| Errores | **0** |
| Omitidos | **0** |
| Estado | **BUILD SUCCESS** |

Los 292 tests corresponden a **229 casos distintos** diseñados en el PDF (EU, IN, CJ, PW, LD, LS, LH y CT) más **8 tests complementarios**, reutilizando casos en los conjuntos de decisiones y MC/DC.

## Cobertura JaCoCo

| Métrica | Cubierto / Total | Porcentaje |
|---|---|---|
| Líneas | 135 / 138 | **97,83 %** |
| Ramas | 76 / 79 | **96,20 %** |
| Instrucciones | 573 / 583 | **98,28 %** |
| Métodos | 36 / 37 | **97,30 %** |

### Cobertura por clase

| Clase | Líneas | Ramas |
|---|---|---|
| `dominio.RecomendadorRiego` | 26/26 (100 %) | 36/36 (100 %) |
| `dominio.LecturaSensores` | 25/25 (100 %) | 14/14 (100 %) |
| `dominio.Recomendacion` | 13/13 (100 %) | 4/4 (100 %) |
| `ui.ControladorRiego` | 28/28 (100 %) | 4/4 (100 %) |
| `ui.LectorDatos` | 22/22 (100 %) | 18/21 (85,7 %) |
| `ui.Consola` | 11/13 (84,6 %) | — |
| `Main` | 2/3 (66,7 %) | — |
| `excepciones.*` (4 clases) | 8/8 (100 %) | — |

Los métodos críticos de negocio (`RecomendadorRiego.recomendar`, `esFranjaInsolacion` y la validación de `LecturaSensores`) quedan al **100 % de líneas y ramas**. Las 3 ramas no cubiertas de `LectorDatos` pertenecen a la cadena de sufijos `d/D/f/F` de `leerDecimal` (solo se diseñó el caso `"12d"`). `Consola` deja sin ejecutar la rama de `IOException` y `Main` la línea de arranque real, ambas sin lógica de negocio.

## Organización de las pruebas

Una clase de test por clase probada, en el mismo paquete:

| Clase de test | Unidad | Casos del PDF | Casos ejecutados |
|---|---|---|---|
| `dominio.RecomendadorRiegoTest` | UP1 (`recomendar`) | EU01–EU16, PW001–PW144, CJ01, CJ02, conjuntos de decisiones y MC/DC de PW | 177 |
| `dominio.LecturaSensoresTest` | UP1 (constructor/setters) | IN01–IN13, subconjuntos de decisiones y MC/DC | 25 |
| `dominio.RecomendacionTest` | UP1 (`esRiego`, D13) | PW045, PW061, PW029 y resto del enum | 4 |
| `ui.LectorDatosTest` | UP2 | LD01–LD13, LS01–LS16, LH01–LH15 y subconjuntos | 66 |
| `ui.ControladorRiegoTest` | UP3 | CT01–CT10 y subconjunto de decisiones/MC/DC | 15 |
| `ui.ConsolaComplementarioTest` | Complementario | flujos UTF-8 y fin de entrada | 3 |
| `MainComplementarioTest` | Complementario | arranque con flujos redirigidos | 1 |
| `DisenoCasosComplementarioTest` | Complementario | combinatoria del apartado 5 (6600) | 1 |

### Conjuntos y etiquetas

Cada caso puede pertenecer a varios conjuntos mediante `@Tag` y proveedores de datos compartidos (`es.uclm.esi.iso2.riego.soporte.CasosPrueba`):

- `eachuse`: EU01–EU16, IN01–IN13, CJ01, CJ02, LD01–LD13, LS01–LS16, LH01–LH15, CT01–CT10.
- `pairwise`: PW001–PW144 (leídos de `src/test/resources/pairwise_completo_riego.csv`), IN01–IN13, CJ01, CJ02.
- `decisiones`: PW029, PW045, PW002, PW005, PW061, PW118, IN01, IN07, IN13, CJ01, CJ02; LD01, LD04, LD09, LS01, LS03, LS09, LS14, LH01, LH05, LH12; CT01, CT02, CT03, CT06, CT07.
- `mcdc`: el conjunto de decisiones más IN03, IN05, IN09, IN11, PW082, PW088, PW121, LD02 y LH02.
- `complementario`: tests extra de `Consola`, `Main`, `Recomendacion` y la combinatoria del apartado 5.

El identificador del caso (`EU01`, `PW045`, `LD11`, `CT10`, …) aparece en el nombre de cada test (`@ParameterizedTest(name = "{0}")`).

### Detalles de implementación

- Los resultados esperados se toman del PDF (Anexo A para PW y Anexo B para UP2/UP3), nunca de ejecutar el código.
- Las excepciones se comprueban con el **tipo exacto** (`assertEquals(claseEsperada, ex.getClass())`), además de mensajes clave cuando el Anexo B los indica.
- `ControladorRiego` se prueba con un doble de `IConsola` en memoria que reproduce el guion y permite simular fin de entrada (`null`).
- `Consola` se prueba con `ByteArrayInputStream`/`ByteArrayOutputStream` en UTF-8.
- No se ha modificado ni desactivado ningún test para forzar que pase.

## Defectos corregidos

Estos dos fallos estaban previstos por el diseño y se confirmaron al implementar las pruebas. Se corrigieron después, en un commit aparte (`1d42898`), con el cambio mínimo.

| ID | Entrada | Esperado (enunciado) | Antes | Después | Corrección |
|---|---|---|---|---|---|
| LD11 | `"12d"` | `LecturaInvalidaException` (no es numérico) | `12.0` | `LecturaInvalidaException` | Rechazar sufijos `d/D/f/F` al final de `leerDecimal` |
| LH09 | `"24:00"` | `HoraInvalidaException` (no existe la hora 24:00) | `00:00` | `HoraInvalidaException` | `ResolverStyle.STRICT` en `leerHora` |

Regresiones comprobadas tras el arreglo: LD12 `"NaN"` sigue devolviendo `NaN`, LD13 `"1e1"` sigue devolviendo `10.0`, LH04 `"9:30"` y LH14 `" 14:00 "` siguen siendo válidos.

## Discrepancias detectadas en el Anexo B

La columna «Resultado observado» del Anexo B contiene errores en cuatro filas de `leerSiNo`; el «Resultado esperado» sí coincide con el comportamiento real y con el código:

| Caso | Texto | Esperado | «Observado» del PDF | Real |
|---|---|---|---|---|
| LS02 | `""` | `LecturaInvalidaException` | `true` | `LecturaInvalidaException` |
| LS08 | `"SÍ"` | `true` | `false` | `true` |
| LS12 | `"NO"` | `false` | `true` | `false` |
| LS13 | `"  s  "` | `true` | `LecturaInvalidaException` | `true` |

No se ha tocado producción por estas filas: sus tests pasan con el resultado esperado.

## Nota sobre JaCoCo y la ruta del proyecto

La ruta del repositorio contiene el carácter `º` (no ASCII). Con Java 25, JaCoCo 0.8.12 no instrumentaba las clases y, además, el lanzador recortaba el último carácter del argumento del agente (`jacoco.exec` → `jacoco.exe`). Se actualizó JaCoCo a **0.8.16** y se añadió `,sessionid=auto` al final del `-javaagent` en la configuración de Surefire: si se recorta un carácter, queda `aut`, que JaCoCo acepta como identificador de sesión, y la ruta `target/jacoco.exec` queda intacta. El informe se sigue generando en `target/site/jacoco/`.

## Reproducción

```bash
git checkout hotfix
mvn clean test surefire-report:report-only
start target/site/jacoco/index.html
start target/reports/surefire.html
```

Este documento está listo para copiarse en la wiki del repositorio.
