package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "movimientos")
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "silo_id")
    private Silo silo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private double kg;

    /** Nivel que quedó en el silo después del movimiento (sirve para el gráfico de historial). */
    @Column(name = "nivel_resultante_kg", nullable = false)
    private double nivelResultanteKg;

    @Column(nullable = false)
    private Instant fecha;

    protected Movimiento() { }

    public Movimiento(Silo silo, TipoMovimiento tipo, double kg, double nivelResultanteKg, Instant fecha) {
        this.silo = silo;
        this.tipo = tipo;
        this.kg = kg;
        this.nivelResultanteKg = nivelResultanteKg;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public Silo getSilo() { return silo; }
    public TipoMovimiento getTipo() { return tipo; }
    public double getKg() { return kg; }
    public double getNivelResultanteKg() { return nivelResultanteKg; }
    public Instant getFecha() { return fecha; }
}
