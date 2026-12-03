package com.upb.exploradormercado.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.upb.exploradormercado.ui.cambio.TiposCambioScreen
import com.upb.exploradormercado.ui.detalle.ProductoDetalleScreen
import com.upb.exploradormercado.ui.detalle.ProductoDetalleViewModel
import com.upb.exploradormercado.ui.favoritos.FavoritosScreen
import com.upb.exploradormercado.ui.productos.ProductosScreen

private const val RUTA_PRODUCTOS = "productos"
private const val RUTA_DETALLE = "detalle"
private const val RUTA_TIPOS_CAMBIO = "tipos_cambio"
private const val RUTA_FAVORITOS = "favoritos"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RUTA_PRODUCTOS) {
        composable(RUTA_PRODUCTOS) {
            ProductosScreen(
                onProductoClick = { id -> navController.navigate("$RUTA_DETALLE/$id") },
                onVerTiposCambio = { navController.navigate(RUTA_TIPOS_CAMBIO) },
                onVerFavoritos = { navController.navigate(RUTA_FAVORITOS) }
            )
        }
        composable(
            route = "$RUTA_DETALLE/{${ProductoDetalleViewModel.ARG_ID}}",
            arguments = listOf(navArgument(ProductoDetalleViewModel.ARG_ID) { type = NavType.IntType })
        ) {
            ProductoDetalleScreen(onVolver = { navController.popBackStack() })
        }
        composable(RUTA_TIPOS_CAMBIO) {
            TiposCambioScreen(onVolver = { navController.popBackStack() })
        }
        composable(RUTA_FAVORITOS) {
            FavoritosScreen(
                onVolver = { navController.popBackStack() },
                onProductoClick = { id -> navController.navigate("$RUTA_DETALLE/$id") }
            )
        }
    }
}
