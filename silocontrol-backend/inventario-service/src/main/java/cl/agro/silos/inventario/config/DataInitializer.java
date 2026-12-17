package cl.agro.silos.inventario.config;

import cl.agro.silos.inventario.model.Alerta;
import cl.agro.silos.inventario.model.Granja;
import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.model.TipoMovimiento;
import cl.agro.silos.inventario.repository.AlertaRepository;
import cl.agro.silos.inventario.repository.GranjaRepository;
import cl.agro.silos.inventario.repository.MovimientoRepository;
import cl.agro.silos.inventario.repository.SiloRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/** Datos ficticios: 2 clientes con sus granjas, para comprobar que cada uno ve solo lo suyo. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final GranjaRepository granjas;
    private final SiloRepository silos;
    private final MovimientoRepository movimientos;
    private final AlertaRepository alertas;

    public DataInitializer(GranjaRepository granjas, SiloRepository silos,
                           MovimientoRepository movimientos, AlertaRepository alertas) {
        this.granjas = granjas;
        this.silos = silos;
        this.movimientos = movimientos;
        this.alertas = alertas;
    }

    @Override
    public void run(String... args) {
        if (granjas.count() > 0) return;

        Granja aromos = granjas.save(new Granja("Granja Los Aromos", "Maule", "cliente@silos.cl"));
        Granja roble = granjas.save(new Granja("Granja El Roble", "O'Higgins", "cliente@silos.cl"));
        Granja norte = granjas.save(new Granja("Planta Pollos Norte", "Metropolitana", "cliente2@silos.cl"));

        crearSilo(aromos, "S1-1", 20000, 0.55);
        crearSilo(aromos, "S1-2", 30000, 0.25);
        crearSilo(roble, "S2-1", 20000, 0.10);
        crearSilo(norte, "S3-1", 40000, 0.45);
        crearSilo(norte, "S3-2", 30000, 0.20);
    }

    private void crearSilo(Granja granja, String codigo, double capacidad, double fraccionActual) {
        double nivelActual = capacidad * fraccionActual;
        Silo silo = silos.save(new Silo(granja, codigo, capacidad, nivelActual));

        // Historial: 7 días de consumo que terminan exactamente en el nivel actual.
        double consumoDiario = capacidad * 0.04;
        double nivel = nivelActual + consumoDiario * 7;
        Instant ahora = Instant.now();
        for (int dia = 7; dia >= 1; dia--) {
            nivel -= consumoDiario;
            movimientos.save(new Movimiento(silo, TipoMovimiento.CONSUMO, consumoDiario, nivel,
                    ahora.minus(dia, ChronoUnit.DAYS)));
        }

        if (silo.porcentaje() < 15.0) {
            String mensaje = "Silo " + codigo + " en nivel crítico ("
                    + String.format(Locale.US, "%.1f", silo.porcentaje()) + "%). Requiere reposición.";
            alertas.save(new Alerta(silo, mensaje, ahora));
        }
    }
}
