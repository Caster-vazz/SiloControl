# Planificación (Trello) y flujo de trabajo (GitHub)

## Tablero Trello

Columnas: **Backlog · En progreso · En revisión · Hecho**. Una tarjeta por tarea, con responsable, fecha y checklist. Etiquetas por indicador de la rúbrica.

| Tarjeta | Etiqueta | Checklist |
|---|---|---|
| Modelo de datos y Room | IE 2.3.1 | Entidades · DAO · BD · seed · tests |
| Validaciones centralizadas | IE 2.2.1 | `Validators` · tests unitarios |
| Login y sesión | IE 2.1.2 | Formulario · validación · sesión local |
| Listado y detalle de silos | IE 2.1.1 | Lista · filtro · detalle · gráfico |
| Formulario de movimientos | IE 2.1.2 | Campos · reglas · foto |
| Formulario nuevo silo | IE 2.1.2 | Campos · unicidad de código |
| Alertas y notificaciones | IE 2.4.1 | Canal · permiso · notificación · pantalla |
| Cámara de evidencia | IE 2.4.1 | FileProvider · captura · miniatura |
| Animaciones | IE 2.2.2 | Barra · gráfico · transiciones · errores |
| Resumen para jefatura | IE 2.1.1 | Totales · por granja · consumo 7 días |
| Documentación | IE 2.3.2 | README · arquitectura · plan de pruebas |
| Entrega | — | Repo público · acceso al docente · AVA grupal · AVA individual |

## Git

- Ramas: `main` (estable) y una rama por tarea: `feature/validaciones`, `feature/camara`, etc. Integrar con **Pull Request** revisado por otro integrante.
- Cada tarea de Trello puede tener un **Issue** en GitHub; el PR lo cierra con `Closes #n`.
- **Commits pequeños y técnicos**, formato `tipo(alcance): descripción en imperativo`.

Ejemplos válidos:

```
feat(data): agrega columna photoUri a Movement y sube la BD a versión 2
feat(domain): centraliza validaciones de formularios en Validators
feat(ui): agrega AppTextField con ícono de estado y mensaje animado
feat(device): captura foto de evidencia con TakePicture y FileProvider
fix(notifications): evita duplicar notificación del mismo silo
test(domain): cubre límites de capacidad en movementKg
docs: agrega trazabilidad con la rúbrica en ARQUITECTURA.md
```

Evitar: `cambios`, `listo`, `fix`, `subiendo`, `avance`.

### Reglas críticas de la entrega

1. **Todos los integrantes deben hacer commits propios** (la participación se evalúa por historial).
2. **No hacer ningún cambio al repositorio después de la fecha de entrega y antes de la evaluación** (aunque sea mínimo): implica nota 1.0 grupal e individual.
3. Subir el código también al AVA grupal (un solo integrante) y activar el AVA individual con nombre, apellido, número de equipo y nombre de la app.
4. Dar acceso al docente y a los integrantes en el repositorio público.
5. No subir `local.properties` (ya está en `.gitignore`). Verificar que `gradle.properties` y `gradle/wrapper/gradle-wrapper.properties` **no** tengan extensión `.txt`.

## Casos de prueba manual

| # | Caso | Pasos | Resultado esperado |
|---|---|---|---|
| 1 | Login inválido | Correo `abc`, clave `123` | Mensajes de error bajo cada campo con ícono rojo |
| 2 | Login incorrecto | `operario@silos.cl` + clave errónea | Banner "Correo o contraseña incorrectos" |
| 3 | Persistencia de sesión | Ingresar, cerrar la app y reabrirla | Entra directo a la pantalla del perfil |
| 4 | Perfiles | Ingresar con cada usuario | Cada uno ve solo sus secciones |
| 5 | Filtro de estado | Elegir "Crítico" | Solo silos críticos |
| 6 | Movimiento inválido | Cargar más de lo que cabe | Error con el máximo permitido |
| 7 | Consumo que lleva a crítico | Consumir hasta < 15 % | Nuevo estado, alerta y notificación |
| 8 | Foto de evidencia | Tomar foto en un movimiento | Miniatura en el formulario y en el historial |
| 9 | Permiso denegado | Rechazar notificaciones | App funciona; Alertas muestra aviso con botón "Activar" |
| 10 | Nuevo silo duplicado | Crear un silo con código existente | Error de código duplicado |
| 11 | Notificación | Tocar la notificación | Abre el detalle del silo |

## Parcial 4: backend y evidencia por integrante

- El enunciado pide ver los commits **de cada integrante tanto en la app como en los microservicios**. Si usan un solo repositorio, repartan el trabajo para que todos tengan commits en `app/` **y** en `backend/`. Si el docente prefiere repositorios separados, `backend/` puede moverse a su propio repositorio sin cambios.
- Ramas sugeridas: `feature/usuarios-service`, `feature/inventario-service`, `feature/crud-silos`, `feature/clima-api`, `feature/pruebas-unitarias`, `feature/apk-firmado`.
- Tarjetas nuevas en Trello: microservicio de usuarios · microservicio de inventario · integración Retrofit · CRUD de silos · API externa · pruebas con MockK · APK firmado · README y evidencias.
- Ejemplos de commits técnicos: `feat(inventario): agrega PUT /api/silos/{id} con validación de capacidad` · `feat(app): consume Open-Meteo y muestra el clima en el detalle del silo` · `test(data): cubre alertas al pasar a crítico en SiloRepository` · `build: configura signingConfig release con keystore.properties`.
- Subir `silocontrol.jks` y `keystore.properties` **es requisito de esta entrega** (la llave es solo del curso).
- Recordatorio: cualquier cambio al repositorio después de la fecha límite implica nota 1.0.

