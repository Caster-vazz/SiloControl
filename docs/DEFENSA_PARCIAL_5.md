# Guía de defensa individual (Parcial 5): 15 minutos, sin ayuda ni IA

La nota depende de lo que **cada uno** demuestre. La **modificación en vivo vale 40 %**.

## Antes de entrar (check de arranque)

1. Los dos microservicios corriendo (`mvn spring-boot:run`) y probados con `curl` o el navegador.
2. App instalada y apuntando al host correcto (`apiHost` si es celular físico).
3. Login con `supervisor@silos.cl` y lista de silos cargada.
4. Proyecto abierto en Android Studio y en el IDE del backend, con los tests ya ejecutados una vez.

Si el proyecto no corre al inicio, **los ítems siguientes valen cero**.

## Guion por los 9 puntos del docente

| # | Qué te piden | Qué mostrar y decir |
|---|---|---|
| 1 | Inicio y entorno | App en emulador o celular, microservicios corriendo, dependencias (Retrofit, Room, Compose; Spring Web, JPA, H2, jjwt) |
| 2 | Arquitectura | MVVM: pantalla → ViewModel → Repository → Room/Retrofit. Backend por capas: model, repo, service, web |
| 3 | Microservicios | usuarios (login/JWT) e inventario (granjas, silos, movimientos). Por qué dos: responsabilidades separadas. Mostrar una llamada en vivo |
| 4 | API externa | `WeatherApiService` + `WeatherRepository`. Diferencia: la API externa es de un tercero (HTTPS, sin token, solo lectura); el microservicio es propio (JWT, CRUD, reglas de negocio) |
| 5 | Persistencia remota | Crear/editar/eliminar un silo desde la app y verlo en la consola H2 (`/h2-console`) |
| 6 | Pruebas unitarias | Ejecutar `SiloRepositoryTest`. Qué se mockea (DAO, API, Notifier con MockK) y qué se prueba (alertas, validaciones, errores de red) |
| 7 | APK firmado | `app-release.apk`, `silocontrol.jks`, `signingConfigs` y `docs/APK_FIRMADO.md` |
| 8 | Colaboración | Tus commits por rama en GitHub y tus tarjetas en Trello |
| 9 | Modificación en vivo | Ver abajo |

## Preguntas que suelen hacer

- **¿Qué pasa si no hay internet?** La app lee de Room; las escrituras fallan con el mensaje «Sin conexión con el servidor» y no tocan la base local.
- **¿Cómo viaja el token?** El login lo guarda en `SessionToken`; el interceptor de OkHttp lo agrega como `Authorization: Bearer`. En la API externa se usa un cliente distinto, sin token.
- **¿Dónde se valida?** En el formulario (`Validators`, para la experiencia) y de nuevo en el servidor (`@Valid` + reglas en `service`, para la seguridad). Nunca solo en la app.
- **¿Por qué Room si ya hay servidor?** Caché para consultar sin conexión y para que la pantalla observe un `Flow`.
- **¿Qué mockeas y por qué?** Todo lo que no es la lógica a probar: red, base de datos y notificaciones, para que la prueba sea rápida y determinista.

## Ejercicios de modificación en vivo (practicar cada uno)

1. **Campo nuevo de punta a punta** (por ejemplo `grano` en el silo): entidad JPA y `SiloDto`/`SiloRequest` → `SiloDto` de Retrofit → `Silo` de Room (subir `version` en `AppDatabase`) → `Mappers.kt` → formulario y tarjeta. Reiniciar el backend y mostrarlo.
2. **Endpoint nuevo:** `GET /api/silos/{id}/movimientos` en `MovimientoController`, declararlo en `InventarioApiService` y usarlo desde el repositorio.
3. **Regla de negocio nueva:** por ejemplo, no permitir consumos mayores al 10 % de la capacidad. Cambiar `MovimientoService.registrar`, `Validators.movementKg` y agregar un test en cada lado.
4. **Corregir un error:** el docente puede romper algo (un umbral, una ruta, un campo). Leer el mensaje de error y rastrearlo capa por capa.
5. **Test nuevo:** agregar un caso a `SiloRepositoryTest` o `ValidatorsTest`, ejecutarlo y explicarlo.

## Reglas de oro

- Si no entiendes una pregunta, pide que la repitan.
- Anota los pasos antes de empezar a modificar código.
- Explica mientras haces: el docente evalúa ambas cosas.
- Sé honesto con lo que no está hecho. No afirmes nada que no puedas mostrar funcionando.
