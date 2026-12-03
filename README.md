# Explorador de productos y mercado (DummyJSON + Frankfurter)

Segundo Parcial – Programación III (UPB) · **Grupo 1**

App Android (Kotlin + Jetpack Compose + MVVM + Retrofit + Room) que muestra el catálogo de productos de **DummyJSON** y convierte cada precio de USD a **EUR** y **BOB** con las tasas de **Frankfurter**.

| API | Endpoint | Uso |
|---|---|---|
| DummyJSON | `https://dummyjson.com/products` | Listado de productos, precios, categorías e imágenes |
| Frankfurter | `https://api.frankfurter.dev/v2/rates?base=USD&quotes=EUR,BOB` | Tipos de cambio USD a EUR y BOB |

## Checkpoints

| Checkpoint | Documento | Etiqueta git |
|---|---|---|
| Habilitador – Compilación | `./gradlew assembleDebug` | — |
| 1 – Diseño de clases y base de datos (20 pts) | [docs/CHECKPOINT-1-DISENO.md](docs/CHECKPOINT-1-DISENO.md) | `checkpoint-1` |
| 2 – Implementación de APIs (40 pts) | [docs/CHECKPOINT-2-APIS.md](docs/CHECKPOINT-2-APIS.md) | `checkpoint-2` |
| 3 – Implementación de base de datos (40 pts) | [docs/CHECKPOINT-3-BASE-DE-DATOS.md](docs/CHECKPOINT-3-BASE-DE-DATOS.md) | `checkpoint-3` |

## Funcionalidades

* Catálogo paginado de DummyJSON (20 por página, **Cargar más**) con imagen, categoría, marca, calificación y descuento.
* Cada precio en **USD, EUR y BOB** con las tasas del día de Frankfurter.
* Detalle del producto con galería de imágenes, stock, descripción y precios convertidos.
* Pantalla de **tipos de cambio** con la tasa inversa y un conversor de montos.
* **Favoritos** guardados en Room (persisten al cerrar la app).
* **Modo sin internet**: catálogo, tasas, favoritos e imágenes ya vistas se leen de la base de datos local.

## Arquitectura

```
Pantalla (Compose) <-- ViewModel (StateFlow) <-- Repositorio <-- RemoteDataSource <-- Retrofit (DummyJSON / Frankfurter)
                                                       ^-------- LocalDataSource  <-- Room (mercado.db)
```

## Cómo ejecutar

1. Abrir la carpeta en Android Studio y pulsar **Sync Now**.
2. Ejecutar en un emulador o teléfono con internet (**Run ▶**).
3. Pruebas unitarias: `./gradlew testDebugUnitTest` (en Windows `.\gradlew.bat testDebugUnitTest`).
4. Pruebas de Room (con emulador abierto): `./gradlew connectedDebugAndroidTest`.

Requisitos: Android Studio reciente con JDK 17 o superior y Android SDK 37.
