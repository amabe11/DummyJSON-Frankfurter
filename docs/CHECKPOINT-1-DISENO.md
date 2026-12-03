# Checkpoint 1 – Diseño de clases y base de datos

**Grupo 1: Explorador de productos y mercado** · APIs de este repositorio: **DummyJSON + Frankfurter**

| API | Endpoint | Qué aporta a la app |
|---|---|---|
| DummyJSON | `https://dummyjson.com/products` | Listado de productos, precios (USD), categorías e imágenes |
| Frankfurter | `https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB` | Tipos de cambio USD → EUR y USD → BOB |

La app muestra el catálogo de DummyJSON y **convierte cada precio a euros y bolivianos** con las tasas de Frankfurter.
Además permite marcar productos como **favoritos** y usar la app **sin internet** (caché en Room).

---

## 1. Arquitectura (MVVM)

```
Vista (Compose) <-- ViewModel <-- Repositorio <-- RemoteDataSource <-- Interfaz de Retrofit <-- Internet (DummyJSON / Frankfurter)
                                       ^
                                       +--------- LocalDataSource  <-- DAO de Room <-- SQLite (mercado.db)
```

Regla de oro: **solo los repositorios** usan las fuentes de datos (Data Sources), y cada fuente de datos habla con **una sola** cosa: Retrofit o Room. Las pantallas solo dibujan el `uiState`.

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Modelo del dominio | `model` | Lo que la app entiende: `ProductoResumen`, `ProductoDetalle`, `TipoCambio`, `Moneda` |
| Fuente remota | `data/remote` | DTO (forma del JSON), interfaces de Retrofit, instancia única de Retrofit |
| Fuente local | `data/local` | Entities (tablas), DAO (operaciones), `MercadoDatabase` |
| Data Sources | `data/remote/*RemoteDataSource`, `data/local/*LocalDataSource` | Una clase por fuente: la remota envuelve el servicio de Retrofit (devuelve DTO), la local envuelve el DAO (devuelve entidades) |
| Contenedor | `data/ContenedorDatos` | Crea una sola vez data sources y repositorios (inyección manual); vive en `MercadoApplication` |
| Repositorios | `data` | Llaman a la API / Room, mapean DTO ↔ modelo ↔ entidad y traducen errores a `Resultado` |
| ViewModel | `ui/*` | Guardan el estado de cada pantalla (`StateFlow`) |
| Vista | `ui/*` | Pantallas Compose: lista, detalle, tipos de cambio, favoritos |

---

## 2. Diagrama de clases

```mermaid
classDiagram
    direction LR

    %% ===== Modelo del dominio =====
    class ProductoResumen {
        +Int id
        +String titulo
        +String categoria
        +String? marca
        +Double precioUsd
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
    }
    class ProductoDetalle {
        +Int id
        +String titulo
        +String descripcion
        +String categoria
        +String? marca
        +Double precioUsd
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
        +List~String~ imagenes
        +aResumen() ProductoResumen
    }
    class Moneda {
        <<enumeration>>
        USD
        EUR
        BOB
        +String codigo
        +String simbolo
    }
    class TipoCambio {
        +Moneda base
        +Moneda moneda
        +Double tasa
        +String fecha
    }
    class PrecioConvertido {
        +Moneda moneda
        +Double monto
    }
    class Resultado~T~ {
        <<sealed>>
    }
    class Exito~T~ { +T datos }
    class Error { +String mensaje }
    Resultado <|-- Exito
    Resultado <|-- Error
    ProductoDetalle ..> ProductoResumen : aResumen()
    TipoCambio --> Moneda
    PrecioConvertido --> Moneda

    %% ===== Fuente remota (Retrofit) =====
    class ProductosResponse {
        +List~ProductoDto~ products
        +Int total
        +Int skip
        +Int limit
    }
    class ProductoDto {
        +Int id
        +String title
        +String description
        +String category
        +Double price
        +Double discountPercentage
        +Double rating
        +Int stock
        +String? brand
        +String thumbnail
        +List~String~ images
    }
    class TasaDto {
        +String date
        +String base
        +String quote
        +Double rate
    }
    class DummyJsonService {
        <<interface>>
        +obtenerProductos(limit, skip) ProductosResponse
        +obtenerProducto(id) ProductoDto
    }
    class FrankfurterService {
        <<interface>>
        +obtenerTasas(base, quotes) List~TasaDto~
    }
    class FabricaRetrofit {
        <<object>>
        +crear(baseUrl) Retrofit
    }
    class RetrofitClient {
        <<object>>
        +DummyJsonService productosApi
        +FrankfurterService cambioApi
    }
    ProductosResponse *-- ProductoDto
    RetrofitClient ..> FabricaRetrofit
    RetrofitClient --> DummyJsonService
    RetrofitClient --> FrankfurterService

    %% ===== Fuente local (Room) =====
    class FavoritoEntity {
        <<Entity favoritos>>
        +Int id PK
        +String titulo
        +String categoria
        +String? marca
        +Double precioUsd
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
        +Long agregadoEn
    }
    class ProductoCacheEntity {
        <<Entity productos_cache>>
        +Int id PK
        +String titulo
        +String categoria
        +String? marca
        +Double precioUsd
        +Double descuentoPorcentaje
        +Double calificacion
        +Int stock
        +String miniaturaUrl
    }
    class TipoCambioEntity {
        <<Entity tipos_cambio>>
        +String moneda PK
        +String base
        +Double tasa
        +String fecha
        +Long actualizadoEn
    }
    class FavoritoDao {
        <<interface>>
        +observarFavoritos() Flow~List~FavoritoEntity~~
        +observarIdsFavoritos() Flow~List~Int~~
        +insertar(favorito)
        +eliminarPorId(id)
    }
    class ProductoCacheDao {
        <<interface>>
        +observarTodos() Flow~List~ProductoCacheEntity~~
        +contar() Int
        +insertarTodos(productos)
        +borrarTodos()
        +reemplazarTodos(productos)
    }
    class TipoCambioDao {
        <<interface>>
        +observarTasas() Flow~List~TipoCambioEntity~~
        +reemplazarTodas(tasas)
    }
    class MercadoDatabase {
        <<RoomDatabase>>
        +favoritoDao() FavoritoDao
        +productoCacheDao() ProductoCacheDao
        +tipoCambioDao() TipoCambioDao
        +obtener(context) MercadoDatabase
    }
    MercadoDatabase --> FavoritoDao
    MercadoDatabase --> ProductoCacheDao
    MercadoDatabase --> TipoCambioDao
    FavoritoDao ..> FavoritoEntity
    ProductoCacheDao ..> ProductoCacheEntity
    TipoCambioDao ..> TipoCambioEntity

    %% ===== Repositorios =====
    class ProductoRepository {
        +observarProductos() Flow~List~ProductoResumen~~
        +cargarSiguientePagina(limite) Resultado~Int~
        +actualizarCatalogo(limite) Resultado~Int~
        +obtenerProducto(id) Resultado~ProductoDetalle~
    }
    class TipoCambioRepository {
        +observarTasas() Flow~List~TipoCambio~~
        +actualizarTasas() Resultado~Int~
    }
    class FavoritosRepository {
        +observarFavoritos() Flow~List~ProductoResumen~~
        +observarIds() Flow~Set~Int~~
        +agregar(producto)
        +quitar(id)
    }
    %% ===== Data Sources =====
    class ProductoRemoteDataSource {
        +obtenerPagina(limite, desplazamiento) List~ProductoDto~
        +obtenerProducto(id) ProductoDto
    }
    class TipoCambioRemoteDataSource {
        +obtenerTasas(base, destinos) List~TasaDto~
    }
    class ProductoLocalDataSource {
        +observarTodos() Flow~List~ProductoCacheEntity~~
        +contar() Int
        +guardarPagina(productos)
        +reemplazarTodo(productos)
    }
    class TipoCambioLocalDataSource {
        +observarTasas() Flow~List~TipoCambioEntity~~
        +guardarTasas(tasas)
    }
    class FavoritoLocalDataSource {
        +observarFavoritos() Flow~List~FavoritoEntity~~
        +observarIds() Flow~List~Int~~
        +guardar(favorito)
        +eliminar(id)
    }
    ProductoRemoteDataSource --> DummyJsonService
    TipoCambioRemoteDataSource --> FrankfurterService
    ProductoLocalDataSource --> ProductoCacheDao
    TipoCambioLocalDataSource --> TipoCambioDao
    FavoritoLocalDataSource --> FavoritoDao

    ProductoRepository --> ProductoRemoteDataSource
    ProductoRepository --> ProductoLocalDataSource
    TipoCambioRepository --> TipoCambioRemoteDataSource
    TipoCambioRepository --> TipoCambioLocalDataSource
    FavoritosRepository --> FavoritoLocalDataSource

    class ContenedorDatos {
        +ProductoRepository productoRepository
        +TipoCambioRepository tipoCambioRepository
        +FavoritosRepository favoritosRepository
    }
    ContenedorDatos ..> ProductoRepository
    ContenedorDatos ..> TipoCambioRepository
    ContenedorDatos ..> FavoritosRepository

    %% ===== ViewModels =====
    class ProductosViewModel {
        +StateFlow~ProductosUiState~ uiState
        +cargarMas()
        +actualizarCatalogo()
        +alternarFavorito(producto)
    }
    class ProductoDetalleViewModel {
        +StateFlow~DetalleUiState~ uiState
        +cargar()
        +alternarFavorito()
    }
    class TiposCambioViewModel {
        +StateFlow~TiposCambioUiState~ uiState
        +actualizar()
        +cambiarMonto(texto)
    }
    class FavoritosViewModel {
        +StateFlow~FavoritosUiState~ uiState
        +quitar(producto)
    }
    ProductosViewModel --> ProductoRepository
    ProductosViewModel --> TipoCambioRepository
    ProductosViewModel --> FavoritosRepository
    ProductoDetalleViewModel --> ProductoRepository
    ProductoDetalleViewModel --> TipoCambioRepository
    ProductoDetalleViewModel --> FavoritosRepository
    TiposCambioViewModel --> TipoCambioRepository
    FavoritosViewModel --> FavoritosRepository
    FavoritosViewModel --> TipoCambioRepository
```

### Del JSON al modelo y a la tabla

| JSON (API) | DTO (`data/remote`) | Modelo (`model`) | Columna (`data/local`) |
|---|---|---|---|
| `id` | `ProductoDto.id` | `ProductoResumen.id` | `id INTEGER PK` |
| `title` | `title` | `titulo` | `titulo TEXT` |
| `category` | `category` | `categoria` | `categoria TEXT` |
| `brand` (puede faltar) | `brand: String?` | `marca: String?` | `marca TEXT NULL` |
| `price` | `price` | `precioUsd` | `precioUsd REAL` |
| `discountPercentage` | `discountPercentage` | `descuentoPorcentaje` | `descuentoPorcentaje REAL` |
| `rating` | `rating` | `calificacion` | `calificacion REAL` |
| `thumbnail` | `thumbnail` | `miniaturaUrl` | `miniaturaUrl TEXT` |
| Frankfurter `quote` | `TasaDto.quote` | `TipoCambio.moneda` | `moneda TEXT PK` |
| Frankfurter `rate` | `TasaDto.rate` | `TipoCambio.tasa` | `tasa REAL` |
| Frankfurter `date` | `TasaDto.date` | `TipoCambio.fecha` | `fecha TEXT` |

---

## 3. Diseño de la base de datos (Room · archivo `mercado.db`)

```mermaid
erDiagram
    favoritos {
        INTEGER id PK "id del producto en DummyJSON"
        TEXT titulo "NOT NULL"
        TEXT categoria "NOT NULL"
        TEXT marca "NULL"
        REAL precioUsd "NOT NULL"
        REAL descuentoPorcentaje "NOT NULL"
        REAL calificacion "NOT NULL"
        INTEGER stock "NOT NULL"
        TEXT miniaturaUrl "NOT NULL"
        INTEGER agregadoEn "NOT NULL, epoch ms (para ordenar)"
    }
    productos_cache {
        INTEGER id PK "id del producto en DummyJSON"
        TEXT titulo "NOT NULL"
        TEXT categoria "NOT NULL"
        TEXT marca "NULL"
        REAL precioUsd "NOT NULL"
        REAL descuentoPorcentaje "NOT NULL"
        REAL calificacion "NOT NULL"
        INTEGER stock "NOT NULL"
        TEXT miniaturaUrl "NOT NULL"
    }
    tipos_cambio {
        TEXT moneda PK "EUR o BOB"
        TEXT base "NOT NULL, USD"
        REAL tasa "NOT NULL"
        TEXT fecha "NOT NULL, AAAA-MM-DD"
        INTEGER actualizadoEn "NOT NULL, epoch ms"
    }
    productos_cache ||--o| favoritos : "mismo id (sin FK)"
```

| Tabla | Para qué | Clave primaria | ¿Se puede borrar? |
|---|---|---|---|
| `favoritos` | Productos que el usuario marcó con el corazón | `id` del producto (ya es único en DummyJSON) | **No**: son decisiones del usuario |
| `productos_cache` | Copia local del catálogo ya descargado (lista sin internet) | `id` del producto | Sí, se puede reconstruir desde la API |
| `tipos_cambio` | Última tasa USD→EUR y USD→BOB descargada | `moneda` (una fila por moneda) | Sí, se reemplaza en cada actualización |

Decisiones:

* `favoritos` y `productos_cache` son tablas **separadas a propósito**: la caché se puede vaciar sin perder los favoritos. No hay llave foránea porque un favorito debe existir aunque la caché esté vacía.
* `favoritos` guarda una copia del producto (no solo el `id`) para poder dibujar la pantalla de Favoritos **sin internet**.
* `tipos_cambio` usa la moneda como clave: al actualizar, `REPLACE` deja siempre una sola fila por moneda.
* Los precios se guardan en USD; la conversión se calcula al mostrar (`List<TipoCambio>.convertir`), así una tasa nueva actualiza todos los precios sin tocar los productos.

### Versiones del esquema (migraciones)

| Versión | Cambio | Migración |
|---|---|---|
| 1 | Tabla `favoritos` (Etapa 1 del manual de persistencia) | — |
| 2 | Tablas `productos_cache` y `tipos_cambio` (Etapa 2: caché offline) | `MIGRACION_1_2`: `CREATE TABLE` de las dos tablas nuevas, conserva los favoritos |

---

## 4. Plan por checkpoint

| Checkpoint | Contenido | Commit / etiqueta |
|---|---|---|
| Habilitador | Proyecto Android (Kotlin + Compose) que compila | incluido en `checkpoint-1` |
| 1 – Diseño (20 pts) | Este documento, modelos del dominio (`model/`), `Resultado`, prueba unitaria de la conversión | `checkpoint-1` |
| 2 – APIs (40 pts) | Retrofit + Gson + OkHttp, DTO, servicios, repositorios, ViewModels y pantallas | `checkpoint-2` |
| 3 – Base de datos (40 pts) | Room: favoritos (v1) y caché offline de productos y tipos de cambio (v2 + migración) | `checkpoint-3` |
