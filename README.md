# ISO2-2026-Grupo3B2.02-Testing-P3

# Problema 3 · Riego de invernaderos (`ISO2-2026-Grupo3B2.02-Testing-P3`)

- **Asignatura:** Ingeniería del Software II (curso 2026/27) — UCLM · Grupo `3B2.02`
- **Paso 1 (Implementación Maven en `develop` bajo principios SOLID):** Realizado por **Pareja 3**.
- **Enunciado:** [`docs/enunciado/T2_ESP_2026-27v1.1.pdf`](docs/enunciado/T2_ESP_2026-27v1.1.pdf) (apartado ET.02.04).

## Descripción del Problema

Sistema en Java que genera una recomendación de riego (`RecomendacionRiego`) para un invernadero a partir de la humedad del suelo, la temperatura ambiente, la previsión de lluvia y la franja horaria, encapsulados en `LecturaInvernadero`.

## Estructura del Proyecto

- `es.uclm.esi.iso2.riego.LecturaInvernadero`: Modelo de datos inmutable con validación de rangos en el constructor.
- `es.uclm.esi.iso2.riego.RecomendacionRiego`: Enumerado con las recomendaciones posibles.
- `es.uclm.esi.iso2.riego.IRiegoService`: Interfaz que define el contrato del servicio de recomendación.
- `es.uclm.esi.iso2.riego.RiegoServiceImpl`: Implementación de las reglas de negocio.
- `es.uclm.esi.iso2.riego.Main`: Clase principal de demostración por consola.

## Decisiones de Diseño

Resumen (detalle completo en [`DECISIONS.md`](DECISIONS.md)):

- **D-01:** validación de rangos en el constructor de `LecturaInvernadero` con `IllegalArgumentException`.
- **D-03/D-04:** límites estrictos según el enunciado; "entre 20% y 40%" es `[20, 40)`; la franja de insolación es `[12:00, 16:00)`.
- **D-05:** las reglas se solapan, por lo que se evalúan por prioridad: Drenaje de Emergencia, franja de insolación (Riego Crítico o Posponer), No Regar, Riego Intenso y Riego Ligero.
- **D-06:** las combinaciones no cubiertas por el enunciado devuelven `SIN_RECOMENDACION`.
- **D-07:** arquitectura SOLID para facilitar el Paso 2 (casos de prueba) y el Paso 3 (JUnit y JaCoCo).

## Compilación y Ejecución

Requisitos: **Java 17** y **Apache Maven 3.x**.

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass=es.uclm.esi.iso2.riego.Main
```
