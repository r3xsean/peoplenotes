package com.example.peoplenotes.navigation

sealed class Screen(val route: String) {
    data object PeopleList : Screen("people_list")
    data object PersonCard : Screen("person_card/{personId}") {
        fun createRoute(personId: Long) = "person_card/$personId"
    }
}
