package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "granjas")
public class Granja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nombre;

    @Column(nullable = false, length = 40)
    private String region;

    /** Correo del cliente dueño. Los silos, movimientos y alertas heredan este dueño. */
    @Column(name = "owner_email", nullable = false, length = 120)
    private String ownerEmail;

    @OneToMany(mappedBy = "granja", cascade = CascadeType.REMOVE)
    private List<Silo> silos = new ArrayList<>();

    protected Granja() { }

    public Granja(String nombre, String region, String ownerEmail) {
        this.nombre = nombre;
        this.region = region;
        this.ownerEmail = ownerEmail;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRegion() { return region; }
    public String getOwnerEmail() { return ownerEmail; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setRegion(String region) { this.region = region; }
    public void setOwnerEmail(String ownerEmail) { this.ownerEmail = ownerEmail; }
}
