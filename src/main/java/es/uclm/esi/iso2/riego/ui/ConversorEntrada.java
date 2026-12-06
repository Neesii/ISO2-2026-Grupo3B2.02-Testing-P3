package es.uclm.esi.iso2.riego.ui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Convierte el texto que escribe el usuario en los datos de una lectura.
 * Solo comprueba el formato; los rangos los valida el dominio (decisión D1).
 */
public class ConversorEntrada {

    /** Formato de la hora en la consola (decisión D8). */
    public static final String PATRON_HORA = "HH:mm";

    private static final DateTimeFormatter FORMATO_HORA =
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT);

    /**
     * @param texto número con punto o coma decimal, por ejemplo {@code 35,5}
     * @return el número leído
     * @throws FormatoInvalidoException si el texto no es un número
     */
    public double convertirNumero(String texto) throws FormatoInvalidoException {
        if (texto == null || texto.isBlank()) {
            throw new FormatoInvalidoException("Hay que escribir un numero.");
        }
        try {
            double valor = Double.parseDouble(texto.trim().replace(',', '.'));
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException e) {
            throw new FormatoInvalidoException("\"" + texto + "\" no es un numero valido.");
        }
    }

    /**
     * @param texto {@code s}, {@code si}, {@code sí}, {@code n} o {@code no}, sin distinguir mayúsculas
     * @return {@code true} si la respuesta es afirmativa
     * @throws FormatoInvalidoException si no es ninguna de esas respuestas
     */
    public boolean convertirSiNo(String texto) throws FormatoInvalidoException {
        String respuesta = texto == null ? "" : texto.trim().toLowerCase();
        switch (respuesta) {
            case "s":
            case "si":
            case "sí":
                return true;
            case "n":
            case "no":
                return false;
            default:
                throw new FormatoInvalidoException("Responde s o n.");
        }
    }

    /**
     * @param texto hora con formato {@code HH:mm}, de 00:00 a 23:59
     * @return la hora leída
     * @throws FormatoInvalidoException si el texto no es una hora válida
     */
    public LocalTime convertirHora(String texto) throws FormatoInvalidoException {
        try {
            return LocalTime.parse(texto == null ? "" : texto.trim(), FORMATO_HORA);
        } catch (DateTimeParseException e) {
            throw new FormatoInvalidoException("\"" + texto + "\" no es una hora valida (" + PATRON_HORA + ").");
        }
    }
}
