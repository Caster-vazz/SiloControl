# Microservicios de SiloControl (Spring Boot 3 · Java 17)

| Servicio | Puerto | Responsabilidad | Base de datos |
|---|---|---|---|
| `usuarios-service` | 8081 | Login y emisión del JWT | H2 (`./data/usuariosdb`) |
| `inventario-service` | 8082 | Granjas, silos (CRUD) y movimientos | H2 (`./data/inventariodb`) |

## Ejecutar

```bash
cd usuarios-service   && mvn spring-boot:run
cd inventario-service && mvn spring-boot:run
```

(O abrir cada carpeta como proyecto Maven en IntelliJ y ejecutar la clase `*Application`.)

## Decisiones técnicas

- **Una carpeta por capa:** `model` (entidades JPA), `repo` (Spring Data), `service` (reglas de negocio y transacciones), `web` (controladores REST), `dto` (contratos JSON), `security` y `error`.
- **JWT compartido:** `usuarios-service` firma el token con `jwt.secret`; `inventario-service` lo valida con la misma clave en `JwtAuthFilter` y aplica permisos por rol con `RoleGuard`.
- **Contraseñas con BCrypt**, nunca en texto plano.
- **Errores uniformes:** toda falla responde `{"message": "..."}` con el código HTTP correcto (400, 401, 403, 404, 409). La app muestra ese mensaje tal cual.
- **Reglas de negocio en el servidor:** el nivel del silo solo cambia al registrar un movimiento; no se puede superar la capacidad ni dejar el nivel bajo 0; los códigos de silo son únicos.
- **H2 en archivo:** persiste entre reinicios y no requiere instalar un motor de base de datos. Para MySQL o PostgreSQL basta cambiar el driver y `spring.datasource.url`.

## Probar sin la app

```bash
TOKEN=$(curl -s -X POST localhost:8081/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"supervisor@silos.cl","password":"Supervisor1"}' | sed 's/.*"token":"\([^"]*\)".*/\1/')
curl -H "Authorization: Bearer $TOKEN" localhost:8082/api/silos
```
