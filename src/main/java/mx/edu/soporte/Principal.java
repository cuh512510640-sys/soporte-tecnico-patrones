package mx.edu.soporte;

import mx.edu.soporte.casosdeuso.CasoUsoAbstractFactory;
import mx.edu.soporte.casosdeuso.CasoUsoBuilder;
import mx.edu.soporte.casosdeuso.CasoUsoFactoryMethod;
import mx.edu.soporte.casosdeuso.CasoUsoIntegrado;
import mx.edu.soporte.casosdeuso.CasoUsoPrototype;
import mx.edu.soporte.casosdeuso.CasoUsoSingleton;

/**
 * Punto de entrada del proyecto: Sistema de gestión de soporte técnico para laboratorios
 * de informática, usado para practicar los 5 patrones de diseño creacionales.
 *
 * Uso:  java mx.edu.soporte.Principal [singleton | factory-method | abstract-factory
 *                                      | builder | prototype | integrado | todos]
 * Sin argumentos ejecuta todos los casos de uso.
 */
public final class Principal {

    private Principal() {
    }

    public static void main(String[] argumentos) {
        String opcion = argumentos.length == 0 ? "todos" : argumentos[0].toLowerCase();

        switch (opcion) {
            case "singleton":
                CasoUsoSingleton.ejecutar();
                break;
            case "factory-method":
                CasoUsoFactoryMethod.ejecutar();
                break;
            case "abstract-factory":
                CasoUsoAbstractFactory.ejecutar();
                break;
            case "builder":
                CasoUsoBuilder.ejecutar();
                break;
            case "prototype":
                CasoUsoPrototype.ejecutar();
                break;
            case "integrado":
                CasoUsoIntegrado.ejecutar();
                break;
            case "todos":
                CasoUsoSingleton.ejecutar();
                CasoUsoFactoryMethod.ejecutar();
                CasoUsoAbstractFactory.ejecutar();
                CasoUsoBuilder.ejecutar();
                CasoUsoPrototype.ejecutar();
                CasoUsoIntegrado.ejecutar();
                break;
            default:
                System.out.println("Opción desconocida: " + opcion);
                System.out.println("Opciones: singleton, factory-method, abstract-factory, "
                        + "builder, prototype, integrado, todos");
                System.exit(1);
        }
    }
}
