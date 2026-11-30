package mx.edu.soporte.pruebas;

import static mx.edu.soporte.pruebas.Afirmaciones.afirmarIgual;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarVerdadero;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import mx.edu.soporte.casosdeuso.CasoUsoAbstractFactory;
import mx.edu.soporte.casosdeuso.CasoUsoBuilder;
import mx.edu.soporte.casosdeuso.CasoUsoFactoryMethod;
import mx.edu.soporte.casosdeuso.CasoUsoIntegrado;
import mx.edu.soporte.casosdeuso.CasoUsoPrototype;
import mx.edu.soporte.casosdeuso.CasoUsoSingleton;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;

/**
 * Pruebas de integración: ejecutan los casos de uso completos y revisan su salida.
 * Así se comprueba que los cinco patrones colaboran sin errores.
 */
public class PruebasIntegracion {

    /** Ejecuta una acción capturando lo que imprime en consola. */
    private String capturarSalida(Runnable accion) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            accion.run();
        } finally {
            System.setOut(original); // siempre se restaura la consola
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Prueba("Los 5 casos de uso individuales se ejecutan sin errores")
    public void casosDeUsoIndividuales() {
        String salida = capturarSalida(() -> {
            CasoUsoSingleton.ejecutar();
            CasoUsoFactoryMethod.ejecutar();
            CasoUsoAbstractFactory.ejecutar();
            CasoUsoBuilder.ejecutar();
            CasoUsoPrototype.ejecutar();
        });
        afirmarVerdadero(salida.contains("¿Son el mismo objeto? true"), "Singleton: misma instancia");
        afirmarVerdadero(salida.contains("[SMS]"), "Factory Method: salió un SMS");
        afirmarVerdadero(salida.contains("mstsc") && salida.contains("ssh soporte@"), "Abstract Factory: ambas familias");
        afirmarVerdadero(salida.contains("Rechazada ->"), "Builder: rechazó la solicitud inválida");
        afirmarVerdadero(salida.contains("el original sigue en 0% (correcto)"), "Prototype: clonado profundo");
    }

    @Prueba("El caso de uso integrado combina los 5 patrones y deja rastro en la bitácora")
    public void casoDeUsoIntegrado() {
        String salida = capturarSalida(CasoUsoIntegrado::ejecutar);
        afirmarVerdadero(salida.contains("1) Singleton"), "Paso Singleton");
        afirmarVerdadero(salida.contains("2) Builder"), "Paso Builder");
        afirmarVerdadero(salida.contains("3) Abstract Factory"), "Paso Abstract Factory");
        afirmarVerdadero(salida.contains("4) Prototype"), "Paso Prototype");
        afirmarVerdadero(salida.contains("5) Factory Method"), "Paso Factory Method");
        afirmarVerdadero(salida.contains("avance 100%"), "La lista quedó completa");
        // La bitácora debe tener al menos: solicitud creada + aviso enviado
        afirmarIgual(2, BitacoraEventos.obtenerInstancia().contarRegistros(),
                "La bitácora debe tener el rastro de la solicitud y del aviso");
    }
}
