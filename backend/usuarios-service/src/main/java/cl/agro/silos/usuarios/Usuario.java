package cl.agro.silos.usuarios;

import jakarta.persistence.*;

/** Entidad persistida en la tabla USUARIOS. La contraseña se guarda con BCrypt, nunca en texto plano. */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String nombre;

    /** OPERARIO, SUPERVISOR o JEFATURA. */
    @Column(nullable = false)
    private String rol;

    protected Usuario() { }

    public Usuario(String email, String passwordHash, String nombre, String rol) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.nombre = nombre;
        this.rol = rol;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getNombre() { return nombre; }
    public String getRol() { return rol; }
}
