package es.uclm.esi.iso2.riego.dominio;

/** Contrato del servicio que recomienda el ciclo de riego de un invernadero. */
public interface IRiegoService {

    /**
     * @param lectura datos de los sensores, ya validados por su constructor
     * @return la recomendación de riego para esa lectura (nunca {@code null})
     * @throws IllegalArgumentException si la lectura es {@code null}
     */
    RecomendacionRiego recomendar(LecturaInvernadero lectura);
}
