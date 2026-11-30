package mx.edu.soporte.pruebas;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotación que marca un método como prueba automática.
 * El {@link EjecutorPruebas} busca estos métodos y los ejecuta.
 * (Funciona igual que @Test de JUnit, pero sin depender de librerías externas.)
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Prueba {

    /** Descripción en español de lo que verifica la prueba. */
    String value();
}
