# Paso 2 · Material de los casos de prueba (Pareja 1)

Material de apoyo del PDF [`ISO2-2026-Grupo3B2.02-Testing-P3.pdf`](../ISO2-2026-Grupo3B2.02-Testing-P3.pdf). Los casos se diseñaron sobre el commit `54c741a` de `develop`.

| Fichero | Qué es |
| :--- | :--- |
| `riego-combinatoria.csv` | Apartado 5: las 256 combinaciones del conjunto de trabajo (`CB-001` … `CB-256`) |
| `riego-each-use.csv` | Apartado 6: each use (`EU-01` … `EU-20`) |
| `riego-pairwise.csv` | Apartado 7: pairwise con AETG (`PW-01` … `PW-32`) |
| `riego-decisiones.csv` | Apartado 8: cobertura de decisiones (`CD-02` … `CD-12`) |
| `riego-mcdc.csv` | Apartado 9: MC/DC (`MC-01` … `MC-34`, sin `MC-11`) |
| `riego.pict` | Modelo para comprobar el apartado 7 con PICT |
| `analisis_riego.py` | Script que reproduce el código, calcula las tablas y comprueba los casos (`python analisis_riego.py`) |

## Para el Paso 3 (Pareja 2)

- Copiad los CSV a `src/test/resources` y usadlos con `@CsvFileSource(resources = "/riego-xxx.csv", numLinesToSkip = 1)`.
- La columna `esperado` tiene la constante de `RecomendacionRiego` (por ejemplo `RIEGO_LIGERO`) o el nombre de la excepción (por ejemplo `HoraNulaException`).
- La hora nula va vacía, y JUnit la convierte en `null`. `NaN` se convierte en `Double.NaN`.
- Los casos de lectura nula (`CD-01` y `MC-11`) no están en los CSV: son un test aparte que llama a `recomendar(null)` y espera `IllegalArgumentException`.
- Como la validación está en el constructor de `LecturaInvernadero`, cread la lectura dentro de `assertThrows` en los casos que esperan una excepción.
- Todos los resultados esperados se han comprobado ejecutando el código del commit `54c741a`.
