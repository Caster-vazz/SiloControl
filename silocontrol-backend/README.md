# SiloControl · Backend (Spring Boot)

Dos microservicios REST que dan servicio a la app Android. Cada uno tiene **su propia base de datos**.

```
 App Android (Retrofit)
        │  JWT en cada petición
   ┌────┴─────────────────────────────┐
   ▼                                  ▼
usuarios-service :8081           inventario-service :8082
cuentas, registro, login         granjas, silos, movimientos, alertas
BD: usuarios-db                  BD: inventario-db
   │                                  ▲
   └── emite el token (JWT) ──────────┘ lo valida con la misma clave secreta
```

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `usuarios-service` | 8081 | Registro (siempre CLIENTE), login, perfil. Contraseñas con **BCrypt**. Emite el JWT. |
| `inventario-service` | 8082 | CRUD de granjas y silos, registro de movimientos, alertas. **Cada cliente ve solo lo suyo.** |

## Requisitos
- **Java 17** o superior
- **Maven 3.9+** (o abrir cada carpeta con IntelliJ IDEA / VS Code, que lo traen integrado)
- Internet la primera vez (descarga dependencias)

## Cómo ejecutar
Abre **dos terminales**, una por servicio:

```bash
cd usuarios-service
mvn spring-boot:run

cd inventario-service
mvn spring-boot:run
```
Comprobación: abre `http://localhost:8082/api/health` → `{"estado":"ok", ...}`.

Pruebas automáticas: `mvn test` dentro de cada carpeta.

## Base de datos
- Por defecto **H2 en archivo** (`./data/*.mv.db`): persistente y sin instalar nada.
- Consola web para mostrar las tablas en la defensa:
  - `http://localhost:8081/h2-console` → JDBC URL `jdbc:h2:file:./data/usuarios-db`, usuario `sa`, clave vacía
  - `http://localhost:8082/h2-console` → JDBC URL `jdbc:h2:file:./data/inventario-db`, usuario `sa`, clave vacía
- **MySQL**: crear `silos_usuarios` y `silos_inventario` y ejecutar con `--spring.profiles.active=mysql`
  (variables `DB_HOST`, `DB_USER`, `DB_PASSWORD`).

## Cuentas de prueba (se cargan al primer arranque)
| Correo | Clave | Perfil |
|---|---|---|
| cliente@silos.cl | Cliente1 | CLIENTE (2 granjas) |
| cliente2@silos.cl | Cliente2 | CLIENTE (1 granja) |
| operario@silos.cl | Operario1 | OPERARIO |
| supervisor@silos.cl | Supervisor1 | SUPERVISOR |
| jefatura@silos.cl | Jefatura1 | JEFATURA |

Las cuentas nuevas creadas desde la app son siempre **CLIENTE**. Los perfiles internos los carga la empresa.

## Endpoints

### usuarios-service (`:8081`)
| Método | Ruta | Descripción | Auth |
|---|---|---|---|
| POST | `/api/auth/registro` | Crea cuenta (rol CLIENTE) y devuelve token | No |
| POST | `/api/auth/login` | Inicia sesión y devuelve token | No |
| GET | `/api/usuarios/me` | Perfil de quien tiene el token | Sí |

### inventario-service (`:8082`)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/health` | Estado del servicio (público) |
| GET / POST | `/api/granjas` | Listar / crear |
| GET / PUT / DELETE | `/api/granjas/{id}` | Obtener / actualizar / eliminar |
| GET / POST | `/api/silos` (`?granjaId=`) | Listar / crear |
| GET / PUT / DELETE | `/api/silos/{id}` | Obtener / actualizar / eliminar |
| GET / POST | `/api/silos/{id}/movimientos` | Historial / registrar carga, descarga o consumo |
| GET | `/api/alertas` | Listar alertas |
| PUT | `/api/alertas/{id}/leida` | Marcar como leída |
| DELETE | `/api/alertas/{id}` | Eliminar |

Todas (salvo las públicas) requieren `Authorization: Bearer <token>`.

## Permisos por perfil
| Acción | CLIENTE | OPERARIO | SUPERVISOR | JEFATURA |
|---|---|---|---|---|
| Ver granjas, silos y alertas | Solo las suyas | Todas | Todas | Todas |
| Crear / editar / borrar granjas, silos y alertas | Las suyas | No | Sí | No |
| Registrar movimientos | En sus silos | Sí | Sí | No |
| Marcar alerta como leída | Las suyas | Sí | Sí | Sí |

## Seguridad (puntos para explicar)
- **Contraseñas:** BCrypt (nunca en texto plano).
- **JWT firmado (HS256):** lleva correo y rol, vence a las 2 horas.
- **La identidad sale del token, no de parámetros**: un cliente no puede pedir datos de otro cambiando un id. Si lo intenta recibe **404** (no revela que existe).
- **El rol no lo elige el cliente:** el registro ignora cualquier rol enviado.
- **Validación en el servidor** (Bean Validation) además de la validación de la app.
- Clave del JWT en variable de entorno `JWT_SECRET` (el valor por defecto es solo de desarrollo).

## Reglas de negocio
- Estado del silo: **≥30 % Normal · 15–29,9 % Advertencia · <15 % Crítico** (se calcula, no se guarda).
- Un movimiento no puede dejar el silo sobre su capacidad ni bajo 0.
- Registrar un movimiento es **una transacción**: actualiza el silo, guarda el movimiento y crea la alerta (o no hace nada).
- La alerta se crea solo al **cruzar** a crítico.
- El nivel de un silo solo cambia por movimientos (así hay trazabilidad); los movimientos no se editan ni se borran.

## Formato de errores
```json
{ "mensaje": "Hay campos inválidos", "errores": { "capacidadKg": "La capacidad mínima es 1.000 kg" } }
```
| Código | Cuándo |
|---|---|
| 400 | Validación o regla de negocio |
| 401 | Sin token, token vencido o credenciales incorrectas |
| 403 | El perfil no puede hacer esa acción |
| 404 | No existe, o es de otro cliente |
| 409 | Correo ya registrado |

## Conexión desde la app Android
- Emulador: `http://10.0.2.2:8081/` y `http://10.0.2.2:8082/` (10.0.2.2 es el computador).
- Celular físico: IP del computador en la misma red Wi-Fi (por ejemplo `http://192.168.1.50:8082/`).
- Como es HTTP sin cifrar, la app necesita habilitar tráfico en texto claro para el desarrollo (siguiente etapa).
- Pruebas manuales de todos los endpoints: archivo `requests.http`.
