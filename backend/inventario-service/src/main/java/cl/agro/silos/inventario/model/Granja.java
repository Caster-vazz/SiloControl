package cl.agro.silos.inventario.model;

import jakarta.persistence.*;

@Entity
@Table(name = "granjas")
public class Granja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String region;

    /** Coordenadas: la app las usa para consultar el clima de la granja (API externa). */
    private double latitud;
    private double longitud;

    protected Granja() { }

    public Granja(String nombre, String region, double latitud, double longitud) {
        this.nombre = nombre;
        this.region = region;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getRegion() { return region; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
}
