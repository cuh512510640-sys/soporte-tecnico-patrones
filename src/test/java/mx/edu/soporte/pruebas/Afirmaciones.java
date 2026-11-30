package mx.edu.soporte.pruebas;

/**
 * Métodos auxiliares para verificar resultados dentro de las pruebas.
 * Si una verificación falla se lanza un {@link AssertionError} con un mensaje en español.
 */
public final class Afirmaciones {

    private Afirmaciones() {
    }

    /** Verifica que la condición sea verdadera. */
    public static void afirmarVerdadero(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    /** Verifica que dos valores sean iguales (usando equals). */
    public static void afirmarIgual(Object esperado, Object actual, String mensaje) {
        boolean iguales = (esperado == null) ? actual == null : esperado.equals(actual);
        if (!iguales) {
            throw new AssertionError(mensaje + " -> esperado: <" + esperado + "> pero fue: <" + actual + ">");
        }
    }

    /** Verifica que dos referencias apunten exactamente al mismo objeto. */
    public static void afirmarMismoObjeto(Object esperado, Object actual, String mensaje) {
        if (esperado != actual) {
            throw new AssertionError(mensaje);
        }
    }

    /** Verifica que dos referencias apunten a objetos distintos. */
    public static void afirmarObjetoDistinto(Object a, Object b, String mensaje) {
        if (a == b) {
            throw new AssertionError(mensaje);
        }
    }

    /** Código que puede lanzar una excepción, usado con {@link #afirmarLanza}. */
    @FunctionalInterface
    public interface Accion {
        void ejecutar() throws Exception;
    }

    /**
     * Verifica que la acción lance una excepción del tipo indicado.
     *
     * @param tipo    clase de excepción esperada.
     * @param accion  código que debe fallar.
     * @param mensaje descripción de la verificación.
     * @return la excepción lanzada (para revisar su texto).
     */
    public static Exception afirmarLanza(Class<? extends Exception> tipo, Accion accion, String mensaje) {
        try {
            accion.ejecutar();
        } catch (Exception error) {
            if (tipo.isInstance(error)) {
                return error;
            }
            throw new AssertionError(mensaje + " -> se esperaba " + tipo.getSimpleName()
                    + " pero se lanzó " + error.getClass().getSimpleName());
        }
        throw new AssertionError(mensaje + " -> no se lanzó " + tipo.getSimpleName());
    }
}
