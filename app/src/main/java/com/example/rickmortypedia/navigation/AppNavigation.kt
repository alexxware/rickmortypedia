package com.example.rickmortypedia.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.toRoute
import com.example.rickmortypedia.screens.DetailsCharacterScreen
import com.example.rickmortypedia.screens.PersonajesScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Home::class
    ){
        composable(Home::class) {
            PersonajesScreen(modifier = modifier) {
                navController.navigate("${Details::class.java.simpleName}/$it")
            }
        }

        composable(
            route = Details::class.java.simpleName + "/{idCharacter}",
            arguments = listOf(
                navArgument("idCharacter"){ type = NavType.IntType }
            )
        ) { navBackStackEntry ->
            val id = navBackStackEntry.arguments!!.getInt("idCharacter")
            DetailsCharacterScreen(idCharacter = id)
        }

    }
}