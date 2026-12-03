# Checkpoint 3 – Implementación de base de datos (Room)

Se siguió el **Manual de Persistencia** en sus dos etapas, aplicado a DummyJSON + Frankfurter.
Base de datos: `mercado.db` · Room 2.8.5 · esquemas exportados en `app/schemas/` (`1.json`, `2.json`).

| Etapa | Qué se construye | Versión de la BD | Commit |
|---|---|---|---|
| 1 | **Favoritos**: corazón en cada producto, guardado en Room | 1 | `Checkpoint 3 (etapa 1)` |
| 2 | **Caché offline**: catálogo y tipos de cambio se ven sin internet | 2 (+ `MIGRACION_1_2`) | `Checkpoint 3 (etapa 2)` / etiqueta `checkpoint-3` |

> Nota de versiones: el manual usa `kapt`. Con AGP 9 / Kotlin 2.2 se usa **KSP** (`ksp(libs.androidx.room.compiler)`), que es el reemplazo oficial y cumple la misma función: generar el código de Room.

## Etapa 1: Favoritos

| Pieza | Archivo | Detalle |
|---|---|---|
| Entity | `data/local/FavoritoEntity.kt` | Tabla `favoritos`. `@PrimaryKey id` (id de DummyJSON) + copia del producto + `agregadoEn` para ordenar |
| DAO | `data/local/FavoritoDao.kt` | `observarFavoritos(): Flow` (ORDER BY agregadoEn DESC), `observarIdsFavoritos(): Flow`, `insertar` (REPLACE), `eliminarPorId` |
| Database | `data/local/MercadoDatabase.kt` | Singleton `obtener(context)` con `@Volatile` + `synchronized` |
| Mapeadores | `data/Mapeadores.kt` | `FavoritoEntity.aResumen()`, `ProductoResumen.aFavorito()` |
| Repositorio | `data/FavoritosRepository.kt` | Hermano de `ProductoRepository`: uno habla con Room, el otro con la API |
| ViewModels | `ProductosViewModel`, `ProductoDetalleViewModel` | Pasan a `AndroidViewModel`; `combine(estadoApi, observarIds())` + `stateIn` |
| ViewModel nuevo | `ui/favoritos/FavoritosViewModel.kt` | Todo sale de Room: funciona sin internet |
| UI | `ProductoCard`, `ProductosScreen`, `ProductoDetalleScreen`, `FavoritosScreen` | Corazón rojo/vacío, contador en la barra, pantalla Favoritos con estado vacío |

## Etapa 2: Caché offline (fuente única de verdad)

```
DummyJSON  --llena-->  productos_cache --Flow--> ProductoRepository   --> ProductosViewModel --> Pantalla
Frankfurter --llena--> tipos_cambio    --Flow--> TipoCambioRepository --/
```

**Regla de oro:** la pantalla nunca muestra lo que llega de la API; siempre muestra lo que hay en Room. La API solo sirve para llenar Room.

| Pieza | Archivo | Detalle |
|---|---|---|
| Entities | `ProductoCacheEntity.kt`, `TipoCambioEntity.kt` | Tablas `productos_cache` (PK `id`) y `tipos_cambio` (PK `moneda`, una fila por moneda) |
| DAO | `ProductoCacheDao.kt` | `observarTodos()` ORDER BY id, `contar()` (= `skip` de la siguiente página), `insertarTodos`, `reemplazarTodos` con `@Transaction` |
| | `TipoCambioDao.kt` | `observarTasas()`, `reemplazarTodas` (REPLACE) |
| Migración | `MercadoDatabase.MIGRACION_1_2` | `version = 2`, `CREATE TABLE` de las dos tablas nuevas, registrada con `addMigrations(...)`. El SQL es idéntico al que genera Room (`schemas/2.json`) |
| Repositorios | `ProductoRepository(local, remoto)` | `observarProductos()`, `hayProductosGuardados()`, `cargarSiguientePagina(limite)`, `actualizarCatalogo(limite)` (si falla la red, **no** borra lo guardado) |
| | `TipoCambioRepository(local, remoto)` | `observarTasas()`, `actualizarTasas()` |
| ViewModel | `ProductosViewModel` | `combine` de **cuatro** flujos: productos (Room), tasas (Room), estado de red y favoritos. Si ya hay caché, **no** llama a DummyJSON al abrir |
| | `ProductoDetalleViewModel`, `TiposCambioViewModel`, `FavoritosViewModel` | Las tasas se leen de Room: los precios en EUR/BOB se ven sin internet |
| Imágenes | `MercadoApplication.kt` + `android:name` en el manifiesto | Coil con `respectCacheHeaders(false)`: las imágenes ya vistas se muestran sin internet |
| UI | `ProductosScreen` | Botón **Actualizar catálogo** (ejercicio 3 del manual) |

## Capa de Data Sources

Cada repositorio ya no llama directamente a Retrofit ni a Room: usa **fuentes de datos**, cada una responsable de **un solo origen**.

```
ViewModel --> ProductoRepository   --> ProductoLocalDataSource    --> ProductoCacheDao   (Room)
                                   \--> ProductoRemoteDataSource   --> DummyJsonService   (Retrofit)
          --> TipoCambioRepository --> TipoCambioLocalDataSource  --> TipoCambioDao      (Room)
                                   \--> TipoCambioRemoteDataSource --> FrankfurterService (Retrofit)
          --> FavoritosRepository  --> FavoritoLocalDataSource    --> FavoritoDao        (Room)
```

| Clase | Archivo | Responsabilidad |
|---|---|---|
| `ProductoRemoteDataSource` | `data/remote/` | Pide páginas y detalle a DummyJSON; devuelve DTO |
| `TipoCambioRemoteDataSource` | `data/remote/` | Pide las tasas a Frankfurter; devuelve DTO |
| `ProductoLocalDataSource` | `data/local/` | Lee/guarda la tabla `productos_cache` |
| `TipoCambioLocalDataSource` | `data/local/` | Lee/guarda la tabla `tipos_cambio` |
| `FavoritoLocalDataSource` | `data/local/` | Lee/guarda la tabla `favoritos` |
| `ContenedorDatos` | `data/` | Crea una sola vez la base de datos, los data sources y los repositorios; vive en `MercadoApplication` y los ViewModels lo usan con `application.contenedor` |

Los **repositorios** coordinan (qué fuente usar, convertir DTO/entidad ↔ modelo, traducir errores a `Resultado`); los **data sources** solo acceden a su origen. Así, cambiar Retrofit o Room solo toca su data source.

## Pruebas

| Tipo | Archivo | Qué comprueba |
|---|---|---|
| Instrumentada (emulador) | `androidTest/.../DaosTest.kt` | Insertar/ordenar/eliminar favoritos, REPLACE, caché ordenada por id, `reemplazarTodos` en transacción, borrar la caché no toca favoritos, una fila por moneda |
| Instrumentada (emulador) | `androidTest/.../MigracionTest.kt` | `MigrationTestHelper`: crea la BD v1 con un favorito, migra a v2, valida el esquema contra `2.json` y comprueba que el favorito sigue ahí |
| Unitaria (JVM) | `test/.../DummyJsonServiceTest.kt` | La página se guarda en la caché y se emite; el `skip` = cantidad guardada; sin internet la caché no se pierde |
| Unitaria (JVM) | `test/.../FrankfurterServiceTest.kt` | Las tasas se guardan y se leen de la tabla; un error no guarda nada |

```
./gradlew testDebugUnitTest            # 15 pruebas
./gradlew connectedDebugAndroidTest    # 6 pruebas (con un emulador abierto)
```

## Verificación manual en el emulador (casos del manual)

| Caso | Resultado |
|---|---|
| **A** – Primera vez con internet | Se descargan 20 productos: `productos_cache` tiene 20 filas y `tipos_cambio` 2 |
| **B** – Ya hay datos, modo avión, app cerrada y abierta | La lista aparece al instante desde Room, **0 peticiones** a DummyJSON, imágenes y precios en EUR/BOB visibles, favoritos intactos |
| **C** – "Cargar más" sin internet | La lista guardada sigue visible y abajo aparece el error con **Reintentar** |
| **D** – Primera vez sin internet | Error a pantalla completa con **Reintentar** |
| **E** – Migración | Con la versión 1 instalada y 2 favoritos, se instaló la versión 2 **sin desinstalar**: `user_version = 2`, los 2 favoritos se conservaron y existen `productos_cache` y `tipos_cambio` |

Para ver la base de datos: **View > Tool Windows > App Inspection > Database Inspector**, elegir `mercado.db`.
