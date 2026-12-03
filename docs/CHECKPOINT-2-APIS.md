# Checkpoint 2 – Implementación de APIs (Retrofit)

Se siguió el **Manual de Retrofit** (etapas 1 a 3 y 5) con las dos APIs del grupo: **DummyJSON** y **Frankfurter**.

## Etapa 1: Instalar Retrofit

| Archivo | Cambio |
|---|---|
| `gradle/libs.versions.toml`, `app/build.gradle.kts` | `retrofit`, `converter-gson`, `kotlinx-coroutines-android`, `logging-interceptor`, `coil-compose`, `navigation-compose`, `lifecycle-viewmodel-compose`; `mockwebserver` para pruebas |
| `settings.gradle.kts` | `mavenCentral()` (ahí vive Retrofit) |
| `app/src/main/AndroidManifest.xml` | `<uses-permission android:name="android.permission.INTERNET" />` |
| `app/build.gradle.kts` | `buildFeatures { buildConfig = true }` para usar `BuildConfig.DEBUG` en el interceptor |

Ninguna de las dos APIs pide API key, por eso no hace falta `local.properties` con claves.

## Etapa 2: Probar la API y crear los DTO

```
GET https://dummyjson.com/products?limit=20&skip=0&select=id,title,category,price,...
{ "products": [ { "id": 1, "title": "Essence Mascara Lash Princess", "price": 9.99, ... } ],
  "total": 194, "skip": 0, "limit": 20 }

GET https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB
[ { "date": "2026-12-03", "base": "USD", "quote": "BOB", "rate": 11.9523 },
  { "date": "2026-12-03", "base": "USD", "quote": "EUR", "rate": 0.92013 } ]
```

| DTO | Archivo | Nota |
|---|---|---|
| `ProductosResponse`, `ProductoDto` | `data/remote/ProductoDtos.kt` | Los campos que algunos productos no traen (`brand`, `discountPercentage`…) son anulables |
| `TasaDto` | `data/remote/TipoCambioDtos.kt` | Frankfurter v2 responde una **lista**, no un objeto: el servicio devuelve `List<TasaDto>` |

Los mapeadores (`data/Mapeadores.kt`) convierten DTO → modelo del dominio (`ProductoResumen`, `ProductoDetalle`, `TipoCambio`).

## Etapa 3: Leer datos con GET en MVVM

```
ProductosScreen --collectAsState--> ProductosViewModel --cargarMas()--> ProductoRepository --> DummyJsonService (@GET products)
                                                    \--cargarTasas()--> TipoCambioRepository --> FrankfurterService (@GET rates)
```

| Capa | Archivo | Qué hace |
|---|---|---|
| Servicios | `data/remote/DummyJsonService.kt` | `@GET("products")` con `@Query limit/skip/select` y `@GET("products/{id}")` con `@Path` |
| | `data/remote/FrankfurterService.kt` | `@GET("rates")` con `@Query base/quotes` |
| Instancia única | `data/remote/FabricaRetrofit.kt`, `RetrofitClient.kt` | Un `OkHttpClient` compartido con timeouts de 15 s y registro `BODY` solo en debug; una instancia de Retrofit por `baseUrl` (ambas terminan en `/`) |
| Repositorios | `data/ProductoRepository.kt`, `data/TipoCambioRepository.kt` | **Únicas clases que llaman a la API**. Devuelven `Resultado.Exito` / `Resultado.Error` |
| Errores | `data/LlamarApi.kt` | `HttpException` → "El servidor respondió con un error (código N)", `IOException` → "No hay conexión", `CancellationException` se vuelve a lanzar |
| ViewModels | `ui/productos/ProductosViewModel.kt` | Lista paginada (20 por página, botón **Cargar más**) + tasas para convertir precios |
| | `ui/detalle/ProductoDetalleViewModel.kt` | Recibe el `id` por navegación (`SavedStateHandle`) |
| | `ui/cambio/TiposCambioViewModel.kt` | Tasas + conversor de montos |
| Pantallas | `ui/productos/ProductosScreen.kt` | Banner con el tipo de cambio del día, tarjetas con precio en USD, EUR y BOB |
| | `ui/detalle/ProductoDetalleScreen.kt` | Galería de imágenes, calificación, stock, descuento, precios convertidos y descripción |
| | `ui/cambio/TiposCambioScreen.kt` | USD→EUR y USD→BOB (y la inversa), conversor de montos, botón Actualizar |
| Navegación | `ui/navigation/AppNavigation.kt` | `productos` → `detalle/{id}` y `tipos_cambio` |

Cada pantalla dibuja **tres estados**: cargando (círculo), error (mensaje + **Reintentar**) y datos.

## Etapa 5: Pruebas sin internet (MockWebServer)

`./gradlew testDebugUnitTest`

| Prueba | Qué comprueba |
|---|---|
| `DummyJsonServiceTest.lista_arma_la_url_con_limit_skip_y_select` | La dirección final es `/products?limit=20&skip=40&select=...` |
| `DummyJsonServiceTest.repositorio_convierte_el_json_en_modelos` | El JSON se convierte en `ProductoResumen`; campos faltantes no rompen la app |
| `DummyJsonServiceTest.detalle_usa_el_id_en_la_ruta_y_lee_las_imagenes` | `@Path` arma `/products/5` |
| `DummyJsonServiceTest.un_404_se_traduce_a_un_error_con_el_codigo` | `HttpException` → mensaje con el código |
| `DummyJsonServiceTest.servidor_caido_se_traduce_a_error_de_conexion` | `IOException` → "No hay conexión" |
| `DummyJsonServiceTest.json_roto_se_traduce_a_error_inesperado` | `JsonSyntaxException` → "Ocurrió un error inesperado" |
| `FrankfurterServiceTest.pide_usd_a_eur_y_bob_y_lee_la_lista` | La dirección es `/v2/rates?base=USD&quotes=EUR,BOB` y la lista se lee bien |
| `FrankfurterServiceTest.ignora_monedas_que_la_app_no_conoce` | Monedas fuera de USD/EUR/BOB se descartan |
| `FrankfurterServiceTest.error_500_se_traduce_a_resultado_error` | Error del servidor → `Resultado.Error` |

## Cómo probar en el emulador

1. Ejecuta la app con internet: aparece el banner del tipo de cambio y 20 productos con su precio en USD, EUR y BOB.
2. Baja hasta el final y toca **Cargar más**: llegan 20 más (194 en total).
3. Toca un producto: se abre el detalle con sus imágenes y precios convertidos.
4. Toca el ícono de cambio de moneda: se ven las tasas y el conversor.
5. Activa el **modo avión** y vuelve a abrir la app: aparece el error con **Reintentar** (la caché sin internet llega en el Checkpoint 3).
6. En Logcat, filtra por `OkHttp` para ver cada petición y respuesta.
