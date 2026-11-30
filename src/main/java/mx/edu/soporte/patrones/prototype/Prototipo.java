package mx.edu.soporte.patrones.prototype;

/**
 * INTERFAZ PROTOTIPO del patrón Prototype.
 *
 * Declara la operación de clonado. Se usa una interfaz propia en lugar de
 * {@link java.lang.Cloneable} porque esta última no declara el método clone() y obliga a
 * trabajar con casting y excepciones; con esta interfaz el tipo devuelto es el correcto.
 *
 * @param <T> tipo de objeto que se clona.
 */
public interface Prototipo<T> {

    /**
     * Crea una copia independiente (profunda) del objeto.
     *
     * @return el nuevo objeto, sin referencias compartidas con el original.
     */
    T clonar();
}
