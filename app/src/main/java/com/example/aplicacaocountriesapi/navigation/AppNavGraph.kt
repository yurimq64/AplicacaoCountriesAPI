package com.example.aplicacaocountriesapi.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.aplicacaocountriesapi.ui.screens.CountryDetailScreen
import com.example.aplicacaocountriesapi.ui.screens.CountryListScreen
import com.example.aplicacaocountriesapi.viewmodel.CountriesViewModel

/**
 * Rotas do app definidas como sealed class para garantir type-safety.
 * Usar strings literais espalhadas pelo código é uma fonte comum de bugs.
 */
sealed class Screen(val route: String) {
    object CountryList : Screen("country_list")
    object CountryDetail : Screen("country_detail/{cca3}") {
        const val ARG_CCA3 = "cca3"
        fun createRoute(cca3: String) = "country_detail/$cca3"
    }
}

/**
 * Grafo de navegação do app.
 *
 * O [CountriesViewModel] é criado aqui (no nível do NavHost) e passado para
 * ambas as telas, garantindo que a mesma instância — e portanto a mesma lista
 * já carregada — seja compartilhada sem uma nova chamada de rede ao navegar
 * para o detalhe e voltar.
 */
@Composable
fun AppNavGraph(navController: NavHostController) {

    // ViewModel compartilhado entre as duas telas
    val viewModel: CountriesViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.CountryList.route
    ) {

        // ── Tela: Lista de Países ──────────────────────────────────────────
        composable(route = Screen.CountryList.route) {
            CountryListScreen(
                viewModel = viewModel,
                onCountryClick = { cca3 ->
                    navController.navigate(Screen.CountryDetail.createRoute(cca3))
                }
            )
        }

        // ── Tela: Detalhe do País ──────────────────────────────────────────
        composable(
            route = Screen.CountryDetail.route,
            arguments = listOf(
                navArgument(Screen.CountryDetail.ARG_CCA3) { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cca3 = backStackEntry.arguments?.getString(Screen.CountryDetail.ARG_CCA3) ?: ""
            CountryDetailScreen(
                cca3 = cca3,
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
