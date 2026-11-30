package mx.edu.soporte.casosdeuso;

/**
 * Utilidad para imprimir encabezados y renglones con formato uniforme en los casos de uso.
 */
final class Consola {

    private Consola() {
        // Clase de utilidad: no se instancia
    }

    /** Imprime un encabezado grande con el nombre del caso de uso. */
    static void titulo(String texto) {
        String linea = "=".repeat(72);
        System.out.println();
        System.out.println(linea);
        System.out.println(" " + texto);
        System.out.println(linea);
    }

    /** Imprime un subtítulo que separa los pasos de un caso de uso. */
    static void paso(String texto) {
        System.out.println();
        System.out.println("--> " + texto);
    }

    /** Imprime un renglón con sangría. */
    static void linea(String texto) {
        System.out.println("    " + texto);
    }
}
