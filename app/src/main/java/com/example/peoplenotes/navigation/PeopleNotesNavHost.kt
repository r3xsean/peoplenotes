package com.example.peoplenotes.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.peoplenotes.ui.peoplelist.PeopleListScreen
import com.example.peoplenotes.ui.personcard.PersonCardScreen

@Composable
fun PeopleNotesNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.PeopleList.route,
    ) {
        composable(Screen.PeopleList.route) {
            PeopleListScreen(
                onNavigateToPerson = { personId ->
                    navController.navigate(Screen.PersonCard.createRoute(personId))
                },
            )
        }
        composable(
            route = Screen.PersonCard.route,
            arguments = listOf(
                navArgument("personId") { type = NavType.LongType },
            ),
        ) { backStackEntry ->
            val personId = backStackEntry.arguments?.getLong("personId") ?: return@composable
            PersonCardScreen(
                personId = personId,
                onNavigateBack = { navController.popBackStack() },
            )
        }
    }
}
