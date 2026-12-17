package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "silo_id")
    private Silo silo;

    @Column(nullable = false, length = 200)
    private String mensaje;

    @Column(nullable = false)
    private Instant fecha;

    @Column(nullable = false)
    private boolean leida = false;

    protected Alerta() { }

    public Alerta(Silo silo, String mensaje, Instant fecha) {
        this.silo = silo;
        this.mensaje = mensaje;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public Silo getSilo() { return silo; }
    public String getMensaje() { return mensaje; }
    public Instant getFecha() { return fecha; }
    public boolean isLeida() { return leida; }
    public void marcarLeida() { this.leida = true; }
}
