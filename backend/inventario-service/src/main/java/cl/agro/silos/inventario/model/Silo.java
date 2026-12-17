package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "silos")
public class Silo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long granjaId;

    @Column(nullable = false, unique = true, length = 10)
    private String codigo;

    @Column(nullable = false)
    private double capacidadKg;

    @Column(nullable = false)
    private double nivelKg;

    /** Epoch en milisegundos de la última actualización. */
    @Column(nullable = false)
    private long actualizadoEn;

    protected Silo() { }

    public Silo(Long granjaId, String codigo, double capacidadKg, double nivelKg, long actualizadoEn) {
        this.granjaId = granjaId;
        this.codigo = codigo;
        this.capacidadKg = capacidadKg;
        this.nivelKg = nivelKg;
        this.actualizadoEn = actualizadoEn;
    }

    public Long getId() { return id; }
    public Long getGranjaId() { return granjaId; }
    public String getCodigo() { return codigo; }
    public double getCapacidadKg() { return capacidadKg; }
    public double getNivelKg() { return nivelKg; }
    public long getActualizadoEn() { return actualizadoEn; }

    public void setGranjaId(Long granjaId) { this.granjaId = granjaId; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public void setCapacidadKg(double capacidadKg) { this.capacidadKg = capacidadKg; }
    public void setNivelKg(double nivelKg) { this.nivelKg = nivelKg; }
    public void setActualizadoEn(long actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
