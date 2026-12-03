# Explorador de productos y mercado (DummyJSON + Frankfurter)

Segundo Parcial – Programación III (UPB) · **Grupo 1**

App Android (Kotlin + Jetpack Compose + MVVM) que muestra el catálogo de productos de **DummyJSON** y convierte cada precio de USD a **EUR** y **BOB** con las tasas de **Frankfurter**.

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

## Cómo ejecutar

1. Abrir la carpeta en Android Studio y pulsar **Sync Now**.
2. Ejecutar en un emulador o teléfono con internet (**Run ▶**).
3. Pruebas unitarias: `./gradlew testDebugUnitTest` (en Windows `.\gradlew.bat testDebugUnitTest`).

Requisitos: Android Studio reciente con JDK 17 o superior y Android SDK 37.
