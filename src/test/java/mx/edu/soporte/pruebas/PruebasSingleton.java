package mx.edu.soporte.pruebas;

import static mx.edu.soporte.pruebas.Afirmaciones.afirmarIgual;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarLanza;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarMismoObjeto;
import static mx.edu.soporte.pruebas.Afirmaciones.afirmarVerdadero;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import mx.edu.soporte.modelo.Prioridad;
import mx.edu.soporte.patrones.singleton.BitacoraEventos;
import mx.edu.soporte.patrones.singleton.ConfiguracionSistema;

/** Pruebas del patrón Singleton. */
public class PruebasSingleton {

    @Prueba("La configuración devuelve siempre el mismo objeto")
    public void configuracionEsUnicaInstancia() {
        afirmarMismoObjeto(ConfiguracionSistema.obtenerInstancia(),
                ConfiguracionSistema.obtenerInstancia(), "Deben ser la misma instancia");
    }

    @Prueba("La configuración es segura entre hilos (20 hilos, una sola instancia)")
    public void configuracionEsSeguraConHilos() throws Exception {
        int hilos = 20;
        ExecutorService pool = Executors.newFixedThreadPool(hilos);
        CountDownLatch salida = new CountDownLatch(1);          // todos los hilos arrancan juntos
        Set<ConfiguracionSistema> distintas = ConcurrentHashMap.newKeySet();

        for (int i = 0; i < hilos; i++) {
            pool.submit(() -> {
                try {
                    salida.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                distintas.add(ConfiguracionSistema.obtenerInstancia());
            });
        }
        salida.countDown();
        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        afirmarIgual(1, distintas.size(), "Todos los hilos deben ver la misma instancia");
        afirmarIgual(1, ConfiguracionSistema.obtenerVecesCreada(), "El constructor debe ejecutarse una sola vez");
    }

    @Prueba("Un cambio en la configuración se ve desde cualquier referencia")
    public void estadoCompartido() {
        ConfiguracionSistema a = ConfiguracionSistema.obtenerInstancia();
        ConfiguracionSistema b = ConfiguracionSistema.obtenerInstancia();
        int original = a.obtenerHorasLimite(Prioridad.MEDIA);
        a.establecerHorasLimite(Prioridad.MEDIA, 10);
        try {
            afirmarIgual(10, b.obtenerHorasLimite(Prioridad.MEDIA), "El cambio debe verse en la otra referencia");
        } finally {
            a.establecerHorasLimite(Prioridad.MEDIA, original); // se restaura para no afectar otras pruebas
        }
    }

    @Prueba("La configuración rechaza horas límite no positivas")
    public void rechazaHorasInvalidas() {
        afirmarLanza(IllegalArgumentException.class,
                () -> ConfiguracionSistema.obtenerInstancia().establecerHorasLimite(Prioridad.BAJA, 0),
                "Horas = 0 debe rechazarse");
    }

    @Prueba("La bitácora devuelve siempre el mismo objeto y acumula registros")
    public void bitacoraEsUnicaYAcumula() {
        afirmarMismoObjeto(BitacoraEventos.obtenerInstancia(), BitacoraEventos.obtenerInstancia(),
                "La bitácora debe ser única");
        BitacoraEventos bitacora = BitacoraEventos.obtenerInstancia();
        int antes = bitacora.contarRegistros();
        bitacora.registrar("Prueba", "Evento de prueba");
        BitacoraEventos.obtenerInstancia().registrar("Prueba", "Otro evento");
        afirmarIgual(antes + 2, bitacora.contarRegistros(), "Debe haber dos registros más");
    }

    @Prueba("La lista de registros de la bitácora no se puede modificar desde fuera")
    public void bitacoraProtegeSusRegistros() {
        afirmarLanza(UnsupportedOperationException.class,
                () -> BitacoraEventos.obtenerInstancia().obtenerRegistros().add("intruso"),
                "La lista devuelta debe ser de solo lectura");
        afirmarVerdadero(BitacoraEventos.obtenerInstancia().contarRegistros() >= 0, "Contador válido");
    }
}
