# Decisiones de Diseño — Problema 3 (Riego de invernaderos)

El enunciado (apartado ET.02.04 del enunciado del segundo trabajo) deja varios puntos abiertos. Estas son las decisiones tomadas.

- **D-01 (Encapsulación y validación en constructor):** `LecturaInvernadero` es inmutable y valida en el constructor, lanzando `IllegalArgumentException`: humedad fuera de `[0, 100]`, temperatura fuera de `[-50, 60]` °C, valores NaN y hora nula.
- **D-02 (Previsión de lluvia):** el enunciado habla de "previsión de lluvia en las próximas 24 horas" y de "lluvia inminente". Se modelan como un único booleano `previsionLluvia`.
- **D-03 (Límites estrictos):** "inferior", "superior" y "por debajo" se interpretan como desigualdades estrictas (`< 20`, `> 25`, `> 60`, `< 5`, `< 10`). "Entre el 20% y el 40%" se interpreta como `[20, 40)`, para ser coherente con "inferior al 40%" de la regla de lluvia y para que el 20% pertenezca a Riego Ligero y no a Riego Intenso (`< 20`).
- **D-04 (Franja de máxima insolación):** `[12:00, 16:00)`, es decir, 12:00 incluida y 16:00 excluida.
- **D-05 (Solapamiento de reglas y prioridad):** las reglas se solapan, así que se evalúan en este orden y gana la primera que se cumple:
  1. **Drenaje de Emergencia** (humedad `> 60` y temperatura `< 5`): es una medida de seguridad y no es un riego, por lo que la franja de insolación no la pospone.
  2. **Franja de insolación**: humedad `< 10` da **Riego Crítico**; en otro caso **Posponer Riego**. Prevalece sobre la regla de lluvia porque el enunciado dice "a menos que la humedad sea inferior al 10%".
  3. **No Regar** (humedad `< 40` y lluvia prevista).
  4. **Riego Intenso** (humedad `< 20`, temperatura `> 25`, sin lluvia).
  5. **Riego Ligero** (humedad `[20, 40)`, temperatura `> 25`, sin lluvia).
  6. En cualquier otro caso, **Sin recomendación**.
- **D-06 (Casos no cubiertos):** el enunciado no define qué hacer con combinaciones como humedad entre 40% y 60% o temperatura moderada. Se devuelve `SIN_RECOMENDACION` en lugar de lanzar una excepción, porque son situaciones normales y no errores.
- **D-07 (Arquitectura SOLID):** se desacopla el contrato (`IRiegoService`) de su implementación (`RiegoServiceImpl`), del modelo de datos (`LecturaInvernadero`) y de la salida por consola (`Main`), para facilitar el diseño de casos de prueba y su automatización con JUnit y JaCoCo.
