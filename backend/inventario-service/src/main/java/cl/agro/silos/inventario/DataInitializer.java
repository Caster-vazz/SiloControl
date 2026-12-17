package cl.agro.silos.inventario;

import cl.agro.silos.inventario.model.Granja;
import cl.agro.silos.inventario.model.Movimiento;
import cl.agro.silos.inventario.model.Silo;
import cl.agro.silos.inventario.model.TipoMovimiento;
import cl.agro.silos.inventario.repo.GranjaRepository;
import cl.agro.silos.inventario.repo.MovimientoRepository;
import cl.agro.silos.inventario.repo.SiloRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Datos ficticios: 3 granjas x 3 silos con 14 días de historial (solo si la base está vacía). */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final long DIA_MS = 86_400_000L;

    private final GranjaRepository granjas;
    private final SiloRepository silos;
    private final MovimientoRepository movimientos;

    public DataInitializer(GranjaRepository granjas, SiloRepository silos, MovimientoRepository movimientos) {
        this.granjas = granjas;
        this.silos = silos;
        this.movimientos = movimientos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (granjas.count() > 0) return;

        List<Granja> lista = granjas.saveAll(List.of(
                new Granja("Granja Los Aromos", "Maule", -35.43, -71.66),
                new Granja("Granja El Roble", "O'Higgins", -34.17, -70.74),
                new Granja("Planta Pollos Norte", "Metropolitana", -33.45, -70.66)));

        Random rnd = new Random(42);
        long ahora = System.currentTimeMillis();
        double[] capacidades = {20_000, 30_000, 40_000};
        int contador = 1;

        for (Granja granja : lista) {
            for (int n = 1; n <= 3; n++) {
                double capacidad = capacidades[n - 1];
                double umbralRecarga = (contador % 3 == 0) ? 0.05 : 0.2; // algunos silos quedan bajos
                double nivel = capacidad * (0.5 + rnd.nextDouble() * 0.5);

                Silo silo = silos.save(new Silo(granja.getId(), "S" + granja.getId() + "-" + n, capacidad, nivel, ahora));
                List<Movimiento> historial = new ArrayList<>();

                for (int d = 14; d >= 1; d--) {
                    double antes = nivel;
                    nivel = Math.max(0.0, nivel - capacidad * (0.03 + rnd.nextDouble() * 0.03));
                    historial.add(new Movimiento(silo.getId(), TipoMovimiento.CONSUMO, antes - nivel, nivel, ahora - d * DIA_MS));
                    if (nivel < capacidad * umbralRecarga) {
                        double carga = capacidad * 0.9 - nivel;
                        nivel += carga;
                        historial.add(new Movimiento(silo.getId(), TipoMovimiento.CARGA, carga, nivel, ahora - d * DIA_MS + 3_600_000L));
                    }
                }
                movimientos.saveAll(historial);
                silo.setNivelKg(nivel);
                silos.save(silo);
                contador++;
            }
        }
    }
}
