package com.example.mobil_programlama_proje.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mobil_programlama_proje.ui.explore.ExploreRoute
import com.example.mobil_programlama_proje.ui.lesson.LessonRoute

object Routes {
    const val EXPLORE = "explore"
    const val LESSON = "lesson"
    const val LESSON_PLACE_ID = "placeId"
    const val LESSON_PATTERN = "$LESSON/{$LESSON_PLACE_ID}"

    fun lesson(placeId: Long) = "$LESSON/$placeId"
}

/** Uygulamanın ekranlar arası geçiş haritası. */
@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.EXPLORE,
        modifier = modifier
    ) {
        composable(Routes.EXPLORE) {
            ExploreRoute(
                onOpenLesson = { placeId -> navController.navigate(Routes.lesson(placeId)) }
            )
        }
        composable(
            route = Routes.LESSON_PATTERN,
            arguments = listOf(navArgument(Routes.LESSON_PLACE_ID) { type = NavType.LongType })
        ) {
            LessonRoute(onBack = { navController.popBackStack() })
        }
    }
}