package com.kelompok1.stevents.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.kelompok1.stevents.ui.calendar.CalendarScreen
import com.kelompok1.stevents.ui.detail.DetailScreen
import com.kelompok1.stevents.ui.form.FormScreen
import com.kelompok1.stevents.ui.settings.SettingsScreen
import com.kelompok1.stevents.ui.week.WeekScreen

@Composable
fun SteventsNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = SteventsRoutes.MINGGU_INI,
        modifier = modifier
    ) {
        composable(SteventsRoutes.MINGGU_INI) {
            WeekScreen(
                onAddClick = { navController.navigate(SteventsRoutes.FORM_TAMBAH) },
                onAgendaClick = { agendaId, tanggal ->
                    navController.navigate(SteventsRoutes.detail(agendaId, tanggal))
                }
            )
        }

        composable(SteventsRoutes.KALENDER) {
            CalendarScreen(
                onAddClick = { navController.navigate(SteventsRoutes.FORM_TAMBAH) },
                onAgendaClick = { agendaId, tanggal ->
                    navController.navigate(SteventsRoutes.detail(agendaId, tanggal))
                }
            )
        }

        composable(SteventsRoutes.PENGATURAN) {
            SettingsScreen()
        }

        composable(
            route = SteventsRoutes.DETAIL,
            arguments = listOf(
                navArgument("agendaId") { type = NavType.LongType },
                navArgument("tanggalKejadian") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val agendaId = backStackEntry.arguments?.getLong("agendaId") ?: return@composable
            val tanggal = backStackEntry.arguments?.getString("tanggalKejadian") ?: return@composable
            DetailScreen(
                agendaId = agendaId,
                tanggalKejadian = tanggal,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(SteventsRoutes.formUbah(agendaId)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(SteventsRoutes.FORM_TAMBAH) {
            FormScreen(
                agendaId = null,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = SteventsRoutes.FORM_UBAH,
            arguments = listOf(
                navArgument("agendaId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val agendaId = backStackEntry.arguments?.getLong("agendaId") ?: return@composable
            FormScreen(
                agendaId = agendaId,
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
