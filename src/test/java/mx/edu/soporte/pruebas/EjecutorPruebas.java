package mx.edu.soporte.pruebas;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Ejecutor de pruebas: recorre las clases de prueba, invoca cada método marcado con
 * {@link Prueba} y muestra un resumen. Termina con código 1 si alguna prueba falla,
 * lo que permite usarlo como "compuerta de calidad" en el flujo agéntico.
 */
public final class EjecutorPruebas {

    // Clases que contienen pruebas
    private static final Class<?>[] CLASES_DE_PRUEBA = {
            PruebasSingleton.class,
            PruebasFactoryMethod.class,
            PruebasAbstractFactory.class,
            PruebasBuilder.class,
            PruebasPrototype.class,
            PruebasIntegracion.class
    };

    private EjecutorPruebas() {
    }

    public static void main(String[] argumentos) throws Exception {
        int total = 0;
        int exitosas = 0;
        int fallidas = 0;

        for (Class<?> clase : CLASES_DE_PRUEBA) {
            System.out.println();
            System.out.println("# " + clase.getSimpleName());

            for (Method metodo : clase.getDeclaredMethods()) {
                Prueba anotacion = metodo.getAnnotation(Prueba.class);
                if (anotacion == null) {
                    continue; // no es una prueba
                }
                total++;
                try {
                    // Se crea una instancia nueva por prueba para que no compartan datos
                    Object instancia = clase.getDeclaredConstructor().newInstance();
                    metodo.invoke(instancia);
                    exitosas++;
                    System.out.println("  [OK]    " + anotacion.value());
                } catch (InvocationTargetException error) {
                    fallidas++;
                    System.out.println("  [FALLO] " + anotacion.value());
                    System.out.println("          " + error.getCause());
                }
            }
        }

        System.out.println();
        System.out.println("=".repeat(60));
        System.out.printf("Resumen: %d pruebas | %d exitosas | %d fallidas%n", total, exitosas, fallidas);
        System.out.println("=".repeat(60));

        if (fallidas > 0) {
            System.exit(1);
        }
    }
}
