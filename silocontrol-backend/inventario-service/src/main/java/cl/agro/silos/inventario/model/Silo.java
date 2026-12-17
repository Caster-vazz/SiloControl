package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "silos")
public class Silo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "granja_id")
    private Granja granja;

    @Column(nullable = false, length = 10)
    private String codigo;

    @Column(name = "capacidad_kg", nullable = false)
    private double capacidadKg;

    @Column(name = "nivel_kg", nullable = false)
    private double nivelKg;

    @Column(name = "actualizado_en", nullable = false)
    private Instant actualizadoEn = Instant.now();

    @OneToMany(mappedBy = "silo", cascade = CascadeType.REMOVE)
    private List<Movimiento> movimientos = new ArrayList<>();

    @OneToMany(mappedBy = "silo", cascade = CascadeType.REMOVE)
    private List<Alerta> alertas = new ArrayList<>();

    protected Silo() { }

    public Silo(Granja granja, String codigo, double capacidadKg, double nivelKg) {
        this.granja = granja;
        this.codigo = codigo;
        this.capacidadKg = capacidadKg;
        this.nivelKg = nivelKg;
    }

    public double porcentaje() {
        return capacidadKg > 0 ? nivelKg / capacidadKg * 100 : 0.0;
    }

    public EstadoSilo estado() {
        return EstadoSilo.desde(porcentaje());
    }

    public void registrarNivel(double nuevoNivel, Instant cuando) {
        this.nivelKg = nuevoNivel;
        this.actualizadoEn = cuando;
    }

    public Long getId() { return id; }
    public Granja getGranja() { return granja; }
    public String getCodigo() { return codigo; }
    public double getCapacidadKg() { return capacidadKg; }
    public double getNivelKg() { return nivelKg; }
    public Instant getActualizadoEn() { return actualizadoEn; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setCapacidadKg(double capacidadKg) { this.capacidadKg = capacidadKg; }
}
