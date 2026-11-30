package com.nathan.musicboxd.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nathan.musicboxd.ui.detail.AlbumDetailScreen
import com.nathan.musicboxd.ui.diary.DiaryScreen
import com.nathan.musicboxd.ui.search.SearchScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.SEARCH) {
        composable(Routes.SEARCH) {
            SearchScreen(
                onAlbumClick = { albumId -> navController.navigate(Routes.album(albumId)) },
                onDiaryClick = { navController.navigate(Routes.DIARY) }
            )
        }
        composable(
            route = Routes.ALBUM,
            arguments = listOf(navArgument("albumId") { type = NavType.StringType })
        ) { backStackEntry ->
            AlbumDetailScreen(
                albumId = backStackEntry.arguments?.getString("albumId").orEmpty(),
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.DIARY) {
            DiaryScreen(onBack = { navController.popBackStack() })
        }
    }
}