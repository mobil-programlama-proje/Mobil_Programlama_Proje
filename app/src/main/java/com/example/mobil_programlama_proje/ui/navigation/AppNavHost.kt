package com.example.mobil_programlama_proje.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobil_programlama_proje.R
import com.example.mobil_programlama_proje.ui.explore.ExploreRoute
import com.example.mobil_programlama_proje.ui.lesson.LessonRoute
import com.example.mobil_programlama_proje.ui.notebook.NotebookRoute
import com.example.mobil_programlama_proje.ui.passport.PassportRoute
import com.example.mobil_programlama_proje.ui.review.ReviewRoute
import com.example.mobil_programlama_proje.ui.shadow.ShadowRoute

object Routes {
    // Alt menü sekmeleri
    const val EXPLORE = "explore"
    const val NOTEBOOK = "notebook"
    const val PASSPORT = "passport"

    // Alt menüsüz ekranlar
    const val REVIEW = "review"

    const val LESSON = "lesson"
    const val LESSON_PLACE_ID = "placeId"
    const val LESSON_PATTERN = "$LESSON/{$LESSON_PLACE_ID}"

    fun lesson(placeId: Long) = "$LESSON/$placeId"

    const val SHADOW = "shadow"
    const val SHADOW_PATTERN = "$SHADOW/{$LESSON_PLACE_ID}"

    fun shadow(placeId: Long) = "$SHADOW/$placeId"
}

/** Alt menüdeki sekmeler. Alt menü yalnızca bu ekranlarda görünür, Ders, Gölge ve Tekrar ekranlarında gizlenir. */
private enum class BottomTab(val route: String, @DrawableRes val icon: Int, @StringRes val label: Int) {
    EXPLORE(Routes.EXPLORE, R.drawable.ic_explore, R.string.nav_explore),
    NOTEBOOK(Routes.NOTEBOOK, R.drawable.ic_notebook, R.string.nav_notebook),
    PASSPORT(Routes.PASSPORT, R.drawable.ic_passport, R.string.nav_passport)
}

/** Uygulamanın ekranlar arası geçiş haritası ve alt menü. */
@Composable
fun AppNavHost(
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BottomTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(painter = painterResource(tab.icon), contentDescription = null) },
                            label = { Text(text = stringResource(tab.label)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.EXPLORE,
            // Kenar boşlukları burada bir kez uygulanır, ekranlar tekrar eklemesin
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // ---------- Alt menü sekmeleri ----------
            composable(Routes.EXPLORE) {
                ExploreRoute(
                    onOpenLesson = { placeId -> navController.navigate(Routes.lesson(placeId)) }
                )
            }
            composable(Routes.NOTEBOOK) {
                NotebookRoute(
                    onStartReview = { navController.navigate(Routes.REVIEW) }
                )
            }
            composable(Routes.PASSPORT) {
                PassportRoute(
                    onOpenLesson = { placeId -> navController.navigate(Routes.lesson(placeId)) },
                    onExploreClick = { navController.navigateToTab(Routes.EXPLORE) },
                    onSignOut = onSignOut
                )
            }

            // ---------- Alt menüsüz ekranlar ----------
            composable(Routes.REVIEW) {
                // ✕ ve bitiş butonu: bir önceki ekrana (Defterim) dön
                ReviewRoute(onClose = { navController.popBackStack() })
            }
            composable(
                route = Routes.LESSON_PATTERN,
                arguments = listOf(navArgument(Routes.LESSON_PLACE_ID) { type = NavType.LongType })
            ) { backStackEntry ->
                val placeId = backStackEntry.arguments?.getLong(Routes.LESSON_PLACE_ID) ?: return@composable
                LessonRoute(
                    onBack = { navController.popBackStack() },
                    onOpenShadowing = { navController.navigate(Routes.shadow(placeId)) }
                )
            }
            composable(
                route = Routes.SHADOW_PATTERN,
                arguments = listOf(navArgument(Routes.LESSON_PLACE_ID) { type = NavType.LongType })
            ) {
                ShadowRoute(onBack = { navController.popBackStack() })
            }
        }
    }
}

/** Alt menü sekmesine geçer: geri yığını şişirmez, sekmenin durumunu korur. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}