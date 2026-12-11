"""Análisis de casos de prueba del Problema 3 (riego de invernaderos), Paso 2 de la Pareja 1.

Modela en Python el código del Equipo 3 (ISO2-2026-Grupo3B2.02-Testing-P3, rama develop, commit 54c741a):
  - el constructor de LecturaInvernadero, que valida los datos (decisiones V1 a V3);
  - RiegoServiceImpl.recomendar(lectura), con sus métodos privados esFranjaMaximaInsolacion y
    recomendarSegunClima (decisiones V4 y R1 a R8), en el orden de la decisión D5 de su README.
Cada decisión se evalúa en cortocircuito, como en Java, y se anota en una traza: así se sabe qué condiciones
evalúa cada caso (apartados 8 y 9).

    python analisis_riego.py                 # comprueba los casos e imprime las tablas en Markdown
    python analisis_riego.py --csv carpeta   # además, un CSV por apartado para el Paso 3
    python analisis_riego.py --json fichero  # además, todos los datos en JSON (los usa el generador del Word)

Si el Equipo 3 cambia el código, hay que cambiar `resultado` y volver a ejecutarlo. Sin dependencias: Python 3.8+.
"""
import itertools
import json
import math
import sys

# ----------------------------------------------------------------------------------------------
# 1. Modelo del código del Equipo 3
# ----------------------------------------------------------------------------------------------
INTENSO, LIGERO, NO_REGAR, DRENAJE = "RIEGO_INTENSO", "RIEGO_LIGERO", "NO_REGAR", "DRENAJE_EMERGENCIA"
CRITICO, POSPONER, SIN = "RIEGO_CRITICO", "POSPONER_RIEGO", "SIN_RECOMENDACION"
ES_RIEGO = {INTENSO, LIGERO, CRITICO}                       # RecomendacionRiego.esRiego()
EXC_HUMEDAD, EXC_TEMPERATURA = "HumedadFueraDeRangoException", "TemperaturaFueraDeRangoException"
EXC_HORA, EXC_LECTURA = "HoraNulaException", "IllegalArgumentException"
NAN = float("nan")
LECTURA_NULA = None                                         # entradas del caso recomendar(null)

# clave: (expresión en Java, condiciones, dónde está)
DECISIONES = {
    "V1": ("Double.isNaN(humedad) || humedad < 0 || humedad > 100",
           ["isNaN(humedad)", "humedad < 0", "humedad > 100"], "constructor de LecturaInvernadero"),
    "V2": ("Double.isNaN(temperatura) || temperatura < -50 || temperatura > 60",
           ["isNaN(temperatura)", "temperatura < -50", "temperatura > 60"], "constructor de LecturaInvernadero"),
    "V3": ("hora == null", ["hora == null"], "constructor de LecturaInvernadero"),
    "V4": ("lectura == null", ["lectura == null"], "recomendar"),
    "R1": ("!hora.isBefore(12:00) && hora.isBefore(16:00)",
           ["!hora.isBefore(12:00)", "hora.isBefore(16:00)"], "esFranjaMaximaInsolacion"),
    "R2": ("humedad > 60 && temperatura < 5", ["humedad > 60", "temperatura < 5"], "recomendar"),
    "R3": ("insolacion && humedad < 10", ["insolacion", "humedad < 10"], "recomendar"),
    "R4": ("humedad < 40 && lluvia", ["humedad < 40", "lluvia"], "recomendarSegunClima"),
    "R5": ("temperatura > 25 && !lluvia", ["temperatura > 25", "!lluvia"], "recomendarSegunClima"),
    "R6": ("humedad < 20", ["humedad < 20"], "recomendarSegunClima"),
    "R7": ("humedad < 40", ["humedad < 40"], "recomendarSegunClima"),
    "R8": ("insolacion && recomendacion.esRiego()", ["insolacion", "recomendacion.esRiego()"], "recomendar"),
}


class Traza:
    """Guarda, por decisión, las condiciones evaluadas (None = no evaluada por cortocircuito) y el resultado."""

    def __init__(self):
        self.decisiones = {}

    def decide(self, clave, condiciones, operador="&&"):
        valores = []
        for c in condiciones:                       # cortocircuito, como && y || de Java
            v = bool(c())
            valores.append(v)
            if (operador == "&&" and not v) or (operador == "||" and v):
                break
        valores += [None] * (len(condiciones) - len(valores))
        evaluados = [v for v in valores if v is not None]
        resultado = all(evaluados) if operador == "&&" else any(evaluados)
        self.decisiones[clave] = (tuple(valores), resultado)
        return resultado


def segundos(hora):
    """'HH:MM' o 'HH:MM:SS' -> segundos desde las 00:00."""
    partes = [int(p) for p in hora.split(":")] + [0]
    return partes[0] * 3600 + partes[1] * 60 + partes[2]


def resultado(entradas, traza=None):
    """Resultado de new LecturaInvernadero(h, t, lluvia, hora) y RiegoServiceImpl.recomendar(lectura):
    la constante del enum RecomendacionRiego o el nombre de la excepción."""
    tr = traza or Traza()
    if entradas is LECTURA_NULA:                                    # recomendar(null)
        tr.decide("V4", [lambda: True])
        return EXC_LECTURA
    h, t, lluvia, hora = entradas
    # Constructor de LecturaInvernadero
    if tr.decide("V1", [lambda: math.isnan(h), lambda: h < 0, lambda: h > 100], "||"):
        return EXC_HUMEDAD
    if tr.decide("V2", [lambda: math.isnan(t), lambda: t < -50, lambda: t > 60], "||"):
        return EXC_TEMPERATURA
    if tr.decide("V3", [lambda: hora is None]):
        return EXC_HORA
    # RiegoServiceImpl.recomendar
    tr.decide("V4", [lambda: False])
    s = segundos(hora)
    insolacion = tr.decide("R1", [lambda: not s < 12 * 3600, lambda: s < 16 * 3600])
    if tr.decide("R2", [lambda: h > 60, lambda: t < 5]):
        return DRENAJE
    if tr.decide("R3", [lambda: insolacion, lambda: h < 10]):
        return CRITICO
    recomendacion = segun_clima(h, t, lluvia, tr)
    if tr.decide("R8", [lambda: insolacion, lambda: recomendacion in ES_RIEGO]):
        return POSPONER
    return recomendacion


def segun_clima(h, t, lluvia, tr):
    if tr.decide("R4", [lambda: h < 40, lambda: lluvia]):
        return NO_REGAR
    if tr.decide("R5", [lambda: t > 25, lambda: not lluvia]):
        if tr.decide("R6", [lambda: h < 20]):
            return INTENSO
        if tr.decide("R7", [lambda: h < 40]):
            return LIGERO
    return SIN


# ----------------------------------------------------------------------------------------------
# 4. Valores de prueba: (valor, técnica, explicación, ¿válido?)
#    CE = clases de equivalencia, VL = valores límite, CdE = conjetura de errores
#    Humedad y temperatura son double: los valores límite usan un decimal (9,9 y 10; 60 y 60,1...).
# ----------------------------------------------------------------------------------------------
VALORES = {
    "humedad": [
        (-10, "CE", "CE1 inválida: humedad < 0", False),
        (-0.1, "VL", "justo por debajo del mínimo (0)", False),
        (0, "VL", "mínimo del dominio", True),
        (5, "CE", "CE2: [0, 10), Riego Crítico en la franja", True),
        (9.9, "VL", "último valor < 10", True),
        (10, "VL", "primer valor ≥ 10: ya no es Riego Crítico", True),
        (15, "CE", "CE3: [10, 20), Riego Intenso", True),
        (19.9, "VL", "último valor < 20", True),
        (20, "VL", "primer valor ≥ 20: Riego Ligero (D3 del README)", True),
        (30, "CE", "CE4: [20, 40), Riego Ligero o No Regar", True),
        (39.9, "VL", "último valor < 40", True),
        (40, "VL", "primer valor ≥ 40: ni Riego Ligero ni No Regar (D3)", True),
        (50, "CE", "CE5: [40, 60], ninguna regla", True),
        (60, "VL", "último valor ≤ 60", True),
        (60.1, "VL", "primer valor > 60: Drenaje de Emergencia si hace frío", True),
        (80, "CE", "CE6: (60, 100]", True),
        (100, "VL", "máximo del dominio", True),
        (100.1, "VL", "justo por encima del máximo (100)", False),
        (110, "CE", "CE7 inválida: humedad > 100", False),
        (NAN, "CdE", "NaN: no es un número; el constructor lo rechaza", False),
    ],
    "temperatura": [
        (-60, "CE", "CE1 inválida: temperatura < −50 (D1 del README)", False),
        (-50.1, "VL", "justo por debajo del mínimo (−50)", False),
        (-50, "VL", "mínimo del dominio", True),
        (0, "CE", "CE2: [−50, 5), Drenaje si la humedad > 60", True),
        (4.9, "VL", "último valor < 5", True),
        (5, "VL", "primer valor ≥ 5: ya no hay Drenaje", True),
        (15, "CE", "CE3: [5, 25]", True),
        (25, "VL", "último valor ≤ 25: no hay riego por calor", True),
        (25.1, "VL", "primer valor > 25: Riego Intenso o Ligero", True),
        (40, "CE", "CE4: (25, 60]", True),
        (60, "VL", "máximo del dominio", True),
        (60.1, "VL", "justo por encima del máximo (60)", False),
        (70, "CE", "CE5 inválida: temperatura > 60", False),
        (NAN, "CdE", "NaN: no es un número; el constructor lo rechaza", False),
    ],
    "lluvia": [
        (True, "CE", "CE1: hay previsión de lluvia", True),
        (False, "CE", "CE2: no hay previsión de lluvia", True),
    ],
    "hora": [
        ("00:00", "VL", "mínimo del dominio: inicio del día", True),
        ("09:00", "CE", "CE1: antes de la franja, [00:00, 12:00)", True),
        ("11:59", "VL", "último minuto antes de la franja", True),
        ("12:00", "VL", "inicio de la franja: dentro (D4 del README)", True),
        ("14:00", "CE", "CE2: dentro de la franja, [12:00, 16:00)", True),
        ("15:59", "VL", "último minuto dentro de la franja", True),
        ("15:59:59", "CdE", "último segundo de la franja: la consola pide HH:mm, pero LocalTime admite segundos", True),
        ("16:00", "VL", "fin de la franja: ya fuera (D4)", True),
        ("20:00", "CE", "CE3: después de la franja, [16:00, 24:00)", True),
        ("23:59", "VL", "máximo del dominio con minutos: fin del día", True),
        (None, "CE", "CE4 inválida: hora nula", False),
    ],
}
ORDEN = ["humedad", "temperatura", "lluvia", "hora"]

# Conjunto de trabajo para combinar (apartados 5 y 7): las fronteras entre clases válidas, que es donde
# cambia la recomendación. Los extremos del dominio (0, 100, −50, 60, 00:00, 23:59) solo separan lo válido
# de lo inválido: se prueban, junto con los inválidos, en each use y en V1 a V3.
TRABAJO = {
    "humedad": [9.9, 10, 19.9, 20, 39.9, 40, 60, 60.1],
    "temperatura": [4.9, 5, 25, 25.1],
    "lluvia": [True, False],
    "hora": ["11:59", "12:00", "15:59", "16:00"],
}


def fmt(v):
    if v is None:
        return "null"
    if v is True:
        return "Sí"
    if v is False:
        return "No"
    if isinstance(v, float):
        return "NaN" if math.isnan(v) else str(v).replace(".", ",")
    return str(v)


def caso(ident, entradas):
    if entradas is LECTURA_NULA:
        celdas = {"humedad": "lectura = null", "temperatura": "—", "lluvia": "—", "hora": "—"}
    else:
        celdas = dict(zip(ORDEN, map(fmt, entradas)))
    return {"id": ident, **celdas, "esperado": resultado(entradas), "_valores": entradas}


# ----------------------------------------------------------------------------------------------
# 6. Each use con TODOS los valores del apartado 4 (como mucho un valor inválido por caso)
# ----------------------------------------------------------------------------------------------
def each_use():
    """Cada variable pone sus valores en orden a partir de una fila (desplazamiento), elegida para que sus
    inválidos no caigan en una fila que ya tiene otro inválido; el resto de filas se rellena con sus
    valores válidos, en orden. Así cada valor aparece al menos una vez y una excepción no oculta otra."""
    n = max(len(VALORES[v]) for v in ORDEN)
    columnas, filas_invalidas = [], set()
    for var in ORDEN:
        vals = VALORES[var]
        validos = [x[0] for x in vals if x[3]]
        for desp in range(n - len(vals) + 1):
            propias = {desp + i for i, x in enumerate(vals) if not x[3]}
            if not propias & filas_invalidas:
                break
        else:
            raise RuntimeError(f"No hay sitio para los inválidos de {var}: cambiad el orden de VALORES")
        filas_invalidas |= propias
        col = [None] * n
        for i, x in enumerate(vals):
            col[desp + i] = x[0]
        resto = [f for f in range(n) if not desp <= f < desp + len(vals)]
        for j, f in enumerate(resto):
            col[f] = validos[j % len(validos)]
        columnas.append(col)
    return [caso(f"EU-{i + 1:02d}", tuple(c[i] for c in columnas)) for i in range(n)]


# ----------------------------------------------------------------------------------------------
# 7. Pairwise con AETG (Automatic Efficient Test Generator), el algoritmo del tema T.04.05
# ----------------------------------------------------------------------------------------------
CANDIDATOS = 50          # candidatos por iteración, como en el artículo original de AETG
EJECUCIONES = 20         # AETG es aleatorio: se ejecuta con las semillas 1 a 20 y se queda el más corto


def pares_de(c):
    """Pares (variable a, valor, variable b, valor) que visita un caso, con a < b. Los valores son índices."""
    return {(a, c[a], b, c[b]) for a, b in itertools.combinations(range(len(c)), 2)}


def aetg(semilla):
    """Devuelve (casos, traza). Cada caso es una tupla de índices de TRABAJO. En cada iteración:
    1) se elige la variable y el valor que aparecen en más pares pendientes;
    2) se ordenan al azar las demás variables;
    3) se da a cada una, en ese orden, el valor que cubre más pares pendientes con los ya elegidos;
    4) se repite CANDIDATOS veces y se queda el candidato que cubre más pares pendientes."""
    import random
    rnd = random.Random(semilla)
    V = [TRABAJO[n] for n in ORDEN]
    k = len(V)
    pendientes = {(a, i, b, j) for a, b in itertools.combinations(range(k), 2)
                  for i in range(len(V[a])) for j in range(len(V[b]))}
    casos, traza = [], []
    while pendientes:
        cuenta = {}
        for a, i, b, j in pendientes:
            cuenta[(a, i)] = cuenta.get((a, i), 0) + 1
            cuenta[(b, j)] = cuenta.get((b, j), 0) + 1
        maximo = max(cuenta.values())
        mejores = sorted(x for x, n in cuenta.items() if n == maximo)
        mejor = None
        for _ in range(CANDIDATOS):
            f, l = rnd.choice(mejores)
            resto = [x for x in range(k) if x != f]
            rnd.shuffle(resto)
            caso_ = {f: l}
            for x in resto:
                def nuevos(v):
                    return sum(1 for y, w in caso_.items() if (min(x, y), v if x < y else w, max(x, y), w if x < y else v) in pendientes)
                puntos = [nuevos(v) for v in range(len(V[x]))]
                tope = max(puntos)
                caso_[x] = rnd.choice([v for v in range(len(V[x])) if puntos[v] == tope])
            c = tuple(caso_[x] for x in range(k))
            n = len(pares_de(c) & pendientes)
            if mejor is None or n > mejor[1]:
                mejor = (c, n, (f, l, maximo), resto)
        c, n, (f, l, maximo), resto = mejor
        pendientes -= pares_de(c)
        casos.append(c)
        traza.append({"primero": (ORDEN[f], fmt(V[f][l]), maximo), "orden": [ORDEN[x] for x in resto],
                      "caso": [fmt(V[x][c[x]]) for x in range(k)], "nuevos": n, "pendientes": len(pendientes)})
    return casos, traza


def pairwise():
    V = [TRABAJO[n] for n in ORDEN]
    total = sum(len(V[a]) * len(V[b]) for a, b in itertools.combinations(range(len(V)), 2))
    cota = max(len(V[a]) * len(V[b]) for a, b in itertools.combinations(range(len(V)), 2))
    tamanos = {}
    mejor = None
    for semilla in range(1, EJECUCIONES + 1):
        casos, traza = aetg(semilla)
        tamanos[semilla] = len(casos)
        if mejor is None or len(casos) < len(mejor[0]):
            mejor = (casos, traza, semilla)
    casos, traza, semilla = mejor
    cubiertos = set().union(*map(pares_de, casos))
    assert len(cubiertos) == total, "AETG no ha cubierto todos los pares"
    lista = [caso(f"PW-{i + 1:02d}", tuple(V[x][c[x]] for x in range(len(V)))) for i, c in enumerate(casos)]
    info = {"semilla": semilla, "tamanos": tamanos, "candidatos": CANDIDATOS, "ejecuciones": EJECUCIONES,
            "traza": traza}
    return lista, total, cota, info


# ----------------------------------------------------------------------------------------------
# 8 y 9. Cobertura de decisiones y MC/DC (casos comprobados con la traza)
# ----------------------------------------------------------------------------------------------
B = (50, 15, False, "09:00")            # lectura válida que no cumple ninguna regla: SIN_RECOMENDACION
CASOS_DECISION = [  # (id, entradas, decisión: resultado que se busca)
    ("CD-01", LECTURA_NULA, {"V4": True}),
    ("CD-02", (-0.1, 15, False, "09:00"), {"V1": True}),
    ("CD-03", (50, 60.1, False, "09:00"), {"V1": False, "V2": True}),
    ("CD-04", (50, 15, False, None), {"V2": False, "V3": True}),
    ("CD-05", (60.1, 4.9, False, "09:00"), {"V3": False, "V4": False, "R1": False, "R2": True}),
    ("CD-06", (9.9, 15, False, "14:00"), {"R1": True, "R2": False, "R3": True}),
    ("CD-07", (30, 15, True, "09:00"), {"R3": False, "R4": True, "R8": False}),
    ("CD-08", (15, 30, False, "09:00"), {"R4": False, "R5": True, "R6": True}),
    ("CD-09", (30, 30, False, "09:00"), {"R6": False, "R7": True}),
    ("CD-10", (50, 30, False, "09:00"), {"R7": False}),
    ("CD-11", (15, 30, False, "14:00"), {"R8": True}),
    ("CD-12", (50, 15, False, "14:00"), {"R5": False}),
]

# (id, decisión, entradas, vector esperado de condiciones, con None = no evaluada)
CASOS_MCDC = [
    ("MC-01", "V1", B, (False, False, False)),
    ("MC-02", "V1", (NAN, 15, False, "09:00"), (True, None, None)),
    ("MC-03", "V1", (-0.1, 15, False, "09:00"), (False, True, None)),
    ("MC-04", "V1", (100.1, 15, False, "09:00"), (False, False, True)),
    ("MC-05", "V2", B, (False, False, False)),
    ("MC-06", "V2", (50, NAN, False, "09:00"), (True, None, None)),
    ("MC-07", "V2", (50, -50.1, False, "09:00"), (False, True, None)),
    ("MC-08", "V2", (50, 60.1, False, "09:00"), (False, False, True)),
    ("MC-09", "V3", (50, 15, False, None), (True,)),
    ("MC-10", "V3", B, (False,)),
    ("MC-11", "V4", LECTURA_NULA, (True,)),
    ("MC-12", "V4", B, (False,)),
    ("MC-13", "R1", (15, 30, False, "12:00"), (True, True)),
    ("MC-14", "R1", (15, 30, False, "11:59"), (False, None)),
    ("MC-15", "R1", (15, 30, False, "16:00"), (True, False)),
    ("MC-16", "R2", (60.1, 4.9, False, "09:00"), (True, True)),
    ("MC-17", "R2", (60, 4.9, False, "09:00"), (False, None)),
    ("MC-18", "R2", (60.1, 5, False, "09:00"), (True, False)),
    ("MC-19", "R3", (9.9, 15, False, "14:00"), (True, True)),
    ("MC-20", "R3", (9.9, 15, False, "09:00"), (False, None)),
    ("MC-21", "R3", (10, 15, False, "14:00"), (True, False)),
    ("MC-22", "R4", (39.9, 15, True, "09:00"), (True, True)),
    ("MC-23", "R4", (40, 15, True, "09:00"), (False, None)),
    ("MC-24", "R4", (39.9, 15, False, "09:00"), (True, False)),
    ("MC-25", "R5", (30, 25.1, False, "09:00"), (True, True)),
    ("MC-26", "R5", (30, 25, False, "09:00"), (False, None)),
    ("MC-27", "R5", (40, 25.1, True, "09:00"), (True, False)),
    ("MC-28", "R6", (19.9, 25.1, False, "09:00"), (True,)),
    ("MC-29", "R6", (20, 25.1, False, "09:00"), (False,)),
    ("MC-30", "R7", (39.9, 25.1, False, "09:00"), (True,)),
    ("MC-31", "R7", (40, 25.1, False, "09:00"), (False,)),
    ("MC-32", "R8", (15, 30, False, "12:00"), (True, True)),
    ("MC-33", "R8", (15, 30, False, "11:59"), (False, None)),
    ("MC-34", "R8", (10, 15, False, "14:00"), (True, False)),
]
# Condición redundante: en R5, «!lluvia» cambia el valor de la decisión, pero no la salida del método. Si hay
# lluvia y se llega a R5, R4 ha sido falsa, así que la humedad es ≥ 40 y R6 y R7 no se cumplen: el resultado
# es SIN_RECOMENDACION con la condición y sin ella. Se comenta en los apartados 9 y 10.
REDUNDANTES = [("R5", "!lluvia", "con lluvia solo se llega a R5 si la humedad es ≥ 40 %, y con esa humedad "
                                 "ni R6 ni R7 se cumplen: el resultado es SIN_RECOMENDACION con la condición y sin ella")]


def comprobar():
    errores = []
    salidas = {d: set() for d in DECISIONES}
    for ident, entradas, esperado in CASOS_DECISION:
        t = Traza()
        resultado(entradas, traza=t)
        for d, r in esperado.items():
            if d not in t.decisiones or t.decisiones[d][1] != r:
                errores.append(f"{ident}: {d} debería ser {r} y es {t.decisiones.get(d)}")
        for d, (_, r) in t.decisiones.items():
            salidas[d].add(r)
    for d, s in salidas.items():
        if s != {True, False}:
            errores.append(f"Cobertura de decisiones incompleta en {d}: {s}")
    for ident, d, entradas, vector in CASOS_MCDC:
        t = Traza()
        resultado(entradas, traza=t)
        if d not in t.decisiones or t.decisiones[d][0] != vector:
            errores.append(f"{ident}: {d} debería evaluar {vector} y evalúa {t.decisiones.get(d)}")
    # Cada condición de cada decisión tiene un par de casos que solo la cambia a ella y cambia la decisión
    for d, (_, conds, _) in DECISIONES.items():
        filas = [(v, Traza()) for _, dd, v, _ in CASOS_MCDC if dd == d]
        vectores = []
        for v, t in filas:
            resultado(v, traza=t)
            vectores.append(t.decisiones[d])
        for i in range(len(conds)):
            if not any(a[0][i] is not None and b[0][i] is not None and a[0][i] != b[0][i] and a[1] != b[1]
                       and all(x == y or x is None or y is None for k, (x, y) in enumerate(zip(a[0], b[0])) if k != i)
                       for a, b in itertools.combinations(vectores, 2)):
                errores.append(f"MC/DC: falta el par de la condición «{conds[i]}» de {d}")
    return errores


def cobertura(casos):
    """Salidas de decisión (verdadero/falso) cubiertas por un conjunto de casos."""
    cubiertas = set()
    for c in casos:
        t = Traza()
        resultado(c["_valores"], traza=t)
        cubiertas |= {(d, r) for d, (_, r) in t.decisiones.items()}
    faltan = [f"{d} = {'V' if r else 'F'}" for d in DECISIONES for r in (True, False) if (d, r) not in cubiertas]
    return len(cubiertas), 2 * len(DECISIONES), faltan


def producto(cuentas):
    total = 1
    for c in cuentas:
        total *= c
    return total


def datos():
    errores = comprobar()
    eu = each_use()
    pw, pares, cota, info_aetg = pairwise()
    combinatoria = [caso(f"CB-{i + 1:03d}", c) for i, c in enumerate(itertools.product(*[TRABAJO[n] for n in ORDEN]))]
    cd = []
    for ident, entradas, objetivo in CASOS_DECISION:
        c = caso(ident, entradas)
        c["objetivo"] = ", ".join(f"{d} = {'V' if r else 'F'}" for d, r in objetivo.items())
        cd.append(c)
    mc, vistos = [], {}
    for ident, d, entradas, vector in CASOS_MCDC:
        c = caso(ident, entradas)
        c["decision"] = d
        c["condiciones"] = ["—" if v is None else ("V" if v else "F") for v in vector]
        clave = (c["humedad"], c["temperatura"], c["lluvia"], c["hora"])
        c["igual_a"] = vistos.get(clave, "")
        vistos.setdefault(clave, ident)
        mc.append(c)
    limpiar = lambda l: [{k: v for k, v in c.items() if not k.startswith("_")} for c in l]
    return {
        "errores": errores,
        "valores": {n: [{"valor": fmt(v[0]), "tecnica": v[1], "explicacion": v[2], "valido": v[3]}
                        for v in VALORES[n]] for n in ORDEN},
        "trabajo": {n: [fmt(v) for v in TRABAJO[n]] for n in ORDEN},
        "cuenta_total": {n: len(VALORES[n]) for n in ORDEN},
        "cuenta_validos": {n: sum(1 for v in VALORES[n] if v[3]) for n in ORDEN},
        "n_total": producto(len(VALORES[n]) for n in ORDEN),
        "n_validos": producto(sum(1 for v in VALORES[n] if v[3]) for n in ORDEN),
        "n_trabajo": len(combinatoria),
        "resultados_combinatoria": {r: sum(1 for c in combinatoria if c["esperado"] == r)
                                    for r in sorted({c["esperado"] for c in combinatoria})},
        "each_use": limpiar(eu), "pairwise": limpiar(pw), "pares": pares, "cota_pairwise": cota,
        "aetg": info_aetg,
        "decisiones": {k: {"expresion": v[0], "condiciones": v[1], "donde": v[2]} for k, v in DECISIONES.items()},
        "casos_decision": limpiar(cd), "casos_mcdc": limpiar(mc), "n_mcdc_unicos": len(vistos),
        "redundantes": [{"decision": d, "condicion": c, "motivo": m} for d, c, m in REDUNDANTES],
        "cobertura_each_use": cobertura(eu), "cobertura_pairwise": cobertura(pw),
        "cobertura_combinatoria": cobertura(combinatoria),
        "_combinatoria": combinatoria,
    }


def tabla(casos, extra=()):
    cab = ["Caso", "Humedad (%)", "Temperatura (°C)", "Lluvia", "Hora", *extra, "Resultado esperado"]
    filas = ["| " + " | ".join(cab) + " |", "|" + " :--- |" * len(cab)]
    for c in casos:
        filas.append("| " + " | ".join([c["id"], c["humedad"], c["temperatura"], c["lluvia"], c["hora"],
                                        *[str(c[e]) for e in extra], c["esperado"]]) + " |")
    return "\n".join(filas)


def guardar_csv(carpeta, d):
    """Un CSV por apartado, para @CsvFileSource(resources = "/riego-xxx.csv", numLinesToSkip = 1).
    La hora nula va vacía (JUnit la convierte en null). Los casos de lectura nula (recomendar(null)) no van
    en el CSV: son un test aparte."""
    import csv
    import os
    os.makedirs(carpeta, exist_ok=True)
    conjuntos = {"combinatoria": d["_combinatoria"], "each-use": d["each_use"], "pairwise": d["pairwise"],
                 "decisiones": d["casos_decision"], "mcdc": d["casos_mcdc"]}
    for nombre, casos in conjuntos.items():
        with open(os.path.join(carpeta, f"riego-{nombre}.csv"), "w", encoding="utf-8", newline="") as f:
            w = csv.writer(f, lineterminator="\n")
            w.writerow(["caso", "humedad", "temperatura", "lluvia", "hora", "esperado"])
            for c in casos:
                if c["humedad"] == "lectura = null":
                    continue
                w.writerow([c["id"], c["humedad"].replace(",", "."), c["temperatura"].replace(",", "."),
                            {"Sí": "true", "No": "false"}[c["lluvia"]], "" if c["hora"] == "null" else c["hora"],
                            c["esperado"]])


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8")
    d = datos()
    if d["errores"]:
        print("ERRORES:\n  " + "\n  ".join(d["errores"]))
        sys.exit(1)
    print("Comprobación de los casos de decisión y de MC/DC: OK\n")
    print(f"Combinatoria con todos los valores del apartado 4: {' × '.join(str(d['cuenta_total'][n]) for n in ORDEN)} = {d['n_total']}")
    print(f"Solo valores válidos: {' × '.join(str(d['cuenta_validos'][n]) for n in ORDEN)} = {d['n_validos']}")
    print(f"Conjunto de trabajo: {' × '.join(str(len(TRABAJO[n])) for n in ORDEN)} = {d['n_trabajo']}"
          f" · resultados: {d['resultados_combinatoria']}")
    for nombre, clave, n in (("Each use", "cobertura_each_use", len(d["each_use"])),
                             ("Pairwise", "cobertura_pairwise", len(d["pairwise"])),
                             ("Combinatoria", "cobertura_combinatoria", d["n_trabajo"])):
        c = d[clave]
        print(f"{nombre}: {n} casos · cobertura de decisiones {c[0]}/{c[1]} (faltan: {', '.join(c[2]) or 'ninguna'})")
    print(f"Pairwise (AETG): {d['pares']} pares, cota inferior {d['cota_pairwise']}, semilla {d['aetg']['semilla']},"
          f" tamaños por semilla {sorted(d['aetg']['tamanos'].values())}")
    print(f"MC/DC: {len(d['casos_mcdc'])} filas, {d['n_mcdc_unicos']} casos distintos\n")
    print("## Each use\n" + tabla(d["each_use"]) + "\n")
    print("## Pairwise\n" + tabla(d["pairwise"]) + "\n")
    print("## Cobertura de decisiones\n" + tabla(d["casos_decision"], ("objetivo",)) + "\n")
    print("## MC/DC\n" + tabla(d["casos_mcdc"], ("decision", "condiciones", "igual_a")))
    if "--csv" in sys.argv:
        carpeta = sys.argv[sys.argv.index("--csv") + 1]
        guardar_csv(carpeta, d)
        print(f"\nCSV guardados en {carpeta}")
    if "--json" in sys.argv:
        d.pop("_combinatoria")
        with open(sys.argv[sys.argv.index("--json") + 1], "w", encoding="utf-8") as f:
            json.dump(d, f, ensure_ascii=False, indent=1)
