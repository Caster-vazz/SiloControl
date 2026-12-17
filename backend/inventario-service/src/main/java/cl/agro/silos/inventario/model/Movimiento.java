package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "movimientos")
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long siloId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private double kg;

    @Column(nullable = false)
    private double nivelResultanteKg;

    @Column(name = "momento_ms", nullable = false)
    private long momentoMs;

    protected Movimiento() { }

    public Movimiento(Long siloId, TipoMovimiento tipo, double kg, double nivelResultanteKg, long momentoMs) {
        this.siloId = siloId;
        this.tipo = tipo;
        this.kg = kg;
        this.nivelResultanteKg = nivelResultanteKg;
        this.momentoMs = momentoMs;
    }

    public Long getId() { return id; }
    public Long getSiloId() { return siloId; }
    public TipoMovimiento getTipo() { return tipo; }
    public double getKg() { return kg; }
    public double getNivelResultanteKg() { return nivelResultanteKg; }
    public long getMomentoMs() { return momentoMs; }
}
