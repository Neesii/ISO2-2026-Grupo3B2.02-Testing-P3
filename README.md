# ISO2-2026-Grupo3B2.02-Testing-P3 · Riego de invernaderos

> **Asignatura:** Ingeniería del Software II (curso 2026/27), ESI Ciudad Real (UCLM) · **Grupo:** 3B2.02
> **Trabajo:** segundo ejercicio de teoría y segunda parte de las prácticas (Parte Testing), entrega el **martes 15/12/2026**
> **Repositorio principal del grupo:** [2026-ISO2-3B2.02](https://github.com/jorgeeprado/2026-ISO2-3B2.02) · [wiki Parte Testing](https://github.com/jorgeeprado/2026-ISO2-3B2.02/wiki/Parte-Testing)

## Quién hace cada paso

**Paso 1: Equipo 3 (Javier, Marcos e Inés).**

| Paso | Qué es | Equipo | Dónde | Estado |
| :--- | :--- | :--- | :--- | :--- |
| **1** | Implementar el programa (Maven, SOLID) | **Equipo 3:** Javier Gómez-Lobo Ramírez, Marcos Díaz-Pavón Romero e Inés Ballesteros Ontalba | rama `develop` | ✅ 07/12/2026 |
| **2** | Diseñar los casos de prueba (apartados de ET.02.01) | **Pareja 1:** Jorge Prado Novillo y Carlos de la Dueña Marques | `docs/ISO2-2026-Grupo3B2.02-Testing-P3.pdf` y wiki | ⏳ hasta el 10/12 |
| **3** | Implementar los casos en JUnit con Surefire y JaCoCo ≥ 80 % | **Pareja 2:** Pedro de la Fuente Pintado y Pablo Sánchez Orozco | rama `hotfix` y wiki | ⏳ hasta el 14/12 |

## Enunciado (ET.02.04 · Tercer problema)

> Una empresa de domótica agrícola requiere el desarrollo de una aplicación que genere recomendaciones sobre el ciclo de riego para invernaderos, en función de la humedad del suelo, la temperatura ambiente, la previsión meteorológica de lluvia y la franja horaria. Para ello, se considerarán las siguientes reglas:
>
> - Si la humedad del suelo es inferior al 20%, la temperatura es superior a 25 ºC y no hay previsión de lluvia en las próximas 24 horas, la recomendación es activar el "Riego Intenso".
> - Si la humedad del suelo está entre el 20% y el 40%, la temperatura es superior a 25 ºC y no hay previsión de lluvia, se activará el "Riego Ligero".
> - Si la humedad del suelo es inferior al 40% pero existe previsión de lluvia inminente, el sistema emitirá la instrucción de "No Regar".
> - Si la humedad del suelo es superior al 60% y la temperatura desciende por debajo de los 5 ºC, se debe activar el "Drenaje de Emergencia" para prevenir la congelación de las raíces.
> - Si el sistema se encuentra en la franja horaria de máxima insolación (de 12:00 a 16:00), se debe posponer cualquier tipo de riego, a menos que la humedad sea inferior al 10%, en cuyo caso se activará el protocolo de "Riego Crítico".

El enunciado completo está en [`docs/enunciado/T2_ESP_2026-27v1.1.pdf`](docs/enunciado/T2_ESP_2026-27v1.1.pdf).

## Decisiones de diseño

El enunciado deja varios casos abiertos («es tu diseño, es tu decisión»). Estas son las decisiones del Equipo 3:

| # | Caso abierto | Decisión | Dónde está en el código |
| :-: | :--- | :--- | :--- |
| D1 | ¿Dónde se validan los datos? | En el **constructor de `LecturaInvernadero`**, que es inmutable. Humedad fuera de [0, 100] % o NaN → `HumedadFueraDeRangoException`; temperatura fuera de [−50, 60] °C o NaN → `TemperaturaFueraDeRangoException`; hora nula → `HoraNulaException`. Las tres heredan de `LecturaInvalidaException`, que es comprobada. El rango de temperatura es el de un sensor de invernadero habitual; el enunciado no lo fija. | `LecturaInvernadero` y excepciones del paquete `dominio` |
| D2 | ¿«Lluvia en las próximas 24 h» y «lluvia inminente» son dos datos? | No: es **un único booleano**, `previsionLluvia`, que significa «hay previsión de lluvia en las próximas 24 h». Con un solo dato las reglas no se contradicen. | `LecturaInvernadero` |
| D3 | ¿Qué límites son estrictos? | «Inferior», «superior» y «por debajo» son **estrictos**: `< 10`, `< 20`, `< 40`, `> 60`, `> 25`, `< 5`. «Entre el 20 % y el 40 %» es **[20, 40)**: el 20 % entra en Riego Ligero (Intenso es `< 20`) y el 40 % no, para ser coherente con el «inferior al 40 %» de la regla de lluvia. | `RiegoServiceImpl` |
| D4 | ¿Las 12:00 y las 16:00 están dentro de la franja? | La franja es **[12:00, 16:00)**: 12:00 está dentro y 16:00 ya no, igual que «de 12 a 16» en un horario. | `RiegoServiceImpl.esFranjaMaximaInsolacion` |
| D5 | Las reglas se solapan: ¿cuál gana? | Se evalúan en este orden: **1)** Drenaje de Emergencia (no es un riego, así que la franja no lo pospone); **2)** en la franja, humedad `< 10` → **Riego Crítico**, aunque se prevea lluvia («a menos que…» es una excepción a la franja); **3)** No Regar, Riego Intenso o Riego Ligero según humedad, temperatura y lluvia; **4)** en la franja, si el resultado de 3 es un riego (Intenso o Ligero), se **pospone**. Lo que no es un riego (No Regar, Sin recomendación) no se pospone, porque no hay nada que posponer. | `RiegoServiceImpl.recomendar` y `RecomendacionRiego.esRiego()` |
| D6 | ¿Qué pasa en los casos que ninguna regla cubre? | Se devuelve **`SIN_RECOMENDACION`** («Sin recomendacion»), no una excepción, porque son lecturas normales: humedad entre 40 y 60 %, humedad `< 40` con temperatura ≤ 25 °C y sin lluvia, humedad `> 60` con temperatura ≥ 5 °C, etc. | `RiegoServiceImpl` |
| D7 | ¿Qué devuelve «posponer»? | Una recomendación propia, **`POSPONER_RIEGO`** («Posponer Riego»). | `RecomendacionRiego` |
| D8 | ¿Cómo entra la hora? | Como parámetro (`LocalTime`), **sin leer el reloj del sistema**, para poder probar cualquier hora. En la consola se escribe con formato `HH:mm` estricto (00:00 a 23:59); si no vale, se avisa y se vuelve a pedir (`FormatoInvalidoException`). Los números admiten coma o punto decimal. | `ConversorEntrada` y `AplicacionRiego` |
| D9 | ¿Tildes en la consola? | Los mensajes de pantalla van **sin tildes** para que se lean bien en cualquier consola de Windows: cmd, PowerShell, Git Bash o un IDE. | `ui` y `RecomendacionRiego` |

## Diseño

```mermaid
classDiagram
    direction LR
    class Main
    namespace ui {
        class AplicacionRiego {
            +ejecutar()
        }
        class Consola {
            +leerLinea(mensaje) String
            +escribir(texto)
        }
        class ConversorEntrada {
            +convertirNumero(texto) double
            +convertirSiNo(texto) boolean
            +convertirHora(texto) LocalTime
        }
    }
    namespace dominio {
        class IRiegoService {
            <<interface>>
            +recomendar(lectura) RecomendacionRiego
        }
        class RiegoServiceImpl
        class LecturaInvernadero {
            +LecturaInvernadero(humedad, temperatura, lluvia, hora)
        }
        class RecomendacionRiego {
            <<enumeration>>
            +esRiego() boolean
        }
        class LecturaInvalidaException
        class HumedadFueraDeRangoException
        class TemperaturaFueraDeRangoException
        class HoraNulaException
    }
    Main ..> AplicacionRiego : crea
    Main ..> RiegoServiceImpl : crea
    AplicacionRiego --> Consola
    AplicacionRiego --> ConversorEntrada
    AplicacionRiego --> IRiegoService
    RiegoServiceImpl ..|> IRiegoService
    RiegoServiceImpl ..> LecturaInvernadero
    RiegoServiceImpl ..> RecomendacionRiego
    LecturaInvalidaException <|-- HumedadFueraDeRangoException
    LecturaInvalidaException <|-- TemperaturaFueraDeRangoException
    LecturaInvalidaException <|-- HoraNulaException
```

| Principio SOLID | Cómo se aplica |
| :--- | :--- |
| **S** · Responsabilidad única | `LecturaInvernadero` valida y guarda los datos, `RiegoServiceImpl` aplica las reglas, `Consola` lee y escribe, `ConversorEntrada` interpreta el texto y `AplicacionRiego` coordina el diálogo. |
| **O** · Abierto/cerrado | Para cambiar las reglas, por ejemplo para otro cultivo, basta con otra clase que implemente `IRiegoService`; no se toca nada más. |
| **L** · Sustitución de Liskov | Cualquier `IRiegoService` sirve a `AplicacionRiego`, y las tres excepciones concretas se tratan como `LecturaInvalidaException`. |
| **I** · Segregación de interfaces | `IRiegoService` solo tiene lo que necesita la aplicación: recomendar. |
| **D** · Inversión de dependencias | La interfaz de usuario depende de `IRiegoService` y recibe sus piezas por constructor. Solo `Main` conoce las implementaciones. El dominio no importa nada del paquete `ui`. |

**El método del enunciado** es `RiegoServiceImpl.recomendar(LecturaInvernadero lectura)`. Las validaciones están en el constructor de `LecturaInvernadero`.

## Cómo compilar y ejecutar

Hace falta un **JDK 17 o superior**. Maven no hace falta: el repositorio trae el *Maven Wrapper* (`mvnw`).

```bash
# Compilar y empaquetar
./mvnw -B package        # Windows (cmd o PowerShell): mvnw.cmd -B package

# Ejecutar
java -jar target/riego.jar
```

Ejemplo de uso:

```text
=== Riego de invernaderos - Recomendacion del ciclo de riego ===
Humedad del suelo (%): 15
Temperatura ambiente (C): 30
Hay prevision de lluvia en las proximas 24 h? (s/n): n
Hora (HH:mm): 09:00
Recomendacion: Riego Intenso
Otra recomendacion? (s/n): n
Hasta pronto!
```

## Ejemplos del comportamiento

Ejemplos de lo que devuelve el programa con las decisiones anteriores, comprobados en la consola. No son los casos de prueba: esos los diseña la Pareja 1 en el Paso 2.

| Humedad | Temperatura | Lluvia | Hora | Recomendación | Por qué |
| ---: | ---: | :-: | :-: | :--- | :--- |
| 15 % | 30 °C | no | 09:00 | Riego Intenso | `< 20`, `> 25` y sin lluvia |
| 20 % | 30 °C | no | 09:00 | Riego Ligero | El 20 % entra en Ligero (D3) |
| 39,9 % | 30 °C | no | 09:00 | Riego Ligero | Justo por debajo del 40 % |
| 40 % | 30 °C | no | 09:00 | Sin recomendación | El 40 % no entra en Ligero (D3 y D6) |
| 30 % | 30 °C | sí | 09:00 | No Regar | `< 40` con lluvia |
| 30 % | 20 °C | no | 09:00 | Sin recomendación | Ninguna regla lo cubre (D6) |
| 70 % | 2 °C | no | 13:00 | Drenaje de Emergencia | No es un riego: la franja no lo pospone (D5) |
| 60 % | 2 °C | no | 09:00 | Sin recomendación | 60 no es «superior al 60 %» (D3) |
| 15 % | 30 °C | no | 12:00 | Posponer Riego | 12:00 está en la franja (D4) |
| 15 % | 30 °C | no | 15:59 | Posponer Riego | Último minuto de la franja |
| 15 % | 30 °C | no | 16:00 | Riego Intenso | 16:00 ya está fuera de la franja (D4) |
| 9,9 % | 30 °C | sí | 13:00 | Riego Crítico | `< 10` en la franja, aunque llueva (D5) |
| 10 % | 30 °C | no | 13:00 | Posponer Riego | 10 no es «inferior al 10 %» |
| 30 % | 20 °C | sí | 13:00 | No Regar | No es un riego: no se pospone (D5) |
| 80 % | 20 °C | no | 13:00 | Sin recomendación | No hay riego que posponer (D5) |
| 150 % | 20 °C | no | 09:00 | Excepción | `HumedadFueraDeRangoException` (D1) |
| 50 % | 80 °C | no | 09:00 | Excepción | `TemperaturaFueraDeRangoException` (D1) |

## Ramas

| Rama | Contenido |
| :--- | :--- |
| `main` | Versión estable: README, enunciado y código |
| `develop` | Código del programa (Paso 1) |
| `hotfix` | Tests JUnit, informes de Surefire y JaCoCo y carpeta `target/` versionada (Paso 3, Pareja 2) |

## Uso de IA

El Equipo 3 preparó el código y este README con ayuda de asistentes de IA (Claude, de Anthropic). Javier Gómez-Lobo, Marcos Díaz-Pavón e Inés Ballesteros revisaron y aprobaron cada punto de la sección *Decisiones de diseño*. Antes de publicarlo, el proyecto se compiló y se probó en la consola con los ejemplos de la tabla anterior.
