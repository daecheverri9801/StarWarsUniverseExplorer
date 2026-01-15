package com.example.starwarsuniverseexplorer.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.starwarsuniverseexplorer.ui.screens.films.FilmDetailScreen
import com.example.starwarsuniverseexplorer.ui.screens.films.FilmsListScreen
import com.example.starwarsuniverseexplorer.ui.screens.home.HomeScreen
import com.example.starwarsuniverseexplorer.ui.screens.people.PeopleListScreen
import com.example.starwarsuniverseexplorer.ui.screens.people.PersonDetailScreen
import com.example.starwarsuniverseexplorer.ui.screens.planets.PlanetDetailScreen
import com.example.starwarsuniverseexplorer.ui.screens.planets.PlanetsListScreen
import com.example.starwarsuniverseexplorer.ui.screens.starships.StarshipDetailScreen
import com.example.starwarsuniverseexplorer.ui.screens.starships.StarshipsListScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onOpenPeople = { navController.navigate(Routes.PEOPLE_LIST) },
                onOpenFilms = { navController.navigate(Routes.FILMS_LIST) },
                onOpenPlanets = { navController.navigate(Routes.PLANETS_LIST) },
                onOpenStarships = { navController.navigate(Routes.STARSHIPS_LIST) }
            )
        }

        composable(Routes.PEOPLE_LIST) {
            PeopleListScreen(
                onBack = { navController.popBackStack() },
                onOpenPerson = { navController.navigate(Routes.personDetail(it)) }
            )
        }

        composable(
            route = Routes.PERSON_DETAIL,
            arguments = listOf(navArgument("personId") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("personId") ?: -1
            PersonDetailScreen(personId = id, onBack = { navController.popBackStack() })
        }

        composable(Routes.FILMS_LIST) {
            FilmsListScreen(
                onBack = { navController.popBackStack() },
                onOpenFilm = { navController.navigate(Routes.filmDetail(it)) }
            )
        }

        composable(
            route = Routes.FILM_DETAIL,
            arguments = listOf(navArgument("filmId") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("filmId") ?: -1
            FilmDetailScreen(filmId = id, onBack = { navController.popBackStack() })
        }

        // --- PLANETS ---
        composable(Routes.PLANETS_LIST) {
            PlanetsListScreen(
                onBack = { navController.popBackStack() },
                onOpenPlanet = { navController.navigate(Routes.planetDetail(it)) }
            )
        }

        composable(
            route = Routes.PLANET_DETAIL,
            arguments = listOf(navArgument("planetId") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("planetId") ?: -1
            PlanetDetailScreen(planetId = id, onBack = { navController.popBackStack() })
        }

        // --- STARSHIPS ---
        composable(Routes.STARSHIPS_LIST) {
            StarshipsListScreen(
                onBack = { navController.popBackStack() },
                onOpenStarship = { navController.navigate(Routes.starshipDetail(it)) }
            )
        }

        composable(
            route = Routes.STARSHIP_DETAIL,
            arguments = listOf(navArgument("starshipId") { type = NavType.IntType })
        ) {
            val id = it.arguments?.getInt("starshipId") ?: -1
            StarshipDetailScreen(starshipId = id, onBack = { navController.popBackStack() })
        }
    }
}
