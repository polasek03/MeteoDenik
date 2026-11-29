package com.example.meteodenik.navigace

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.meteodenik.ui.detail.DetailObrazovka
import com.example.meteodenik.ui.mesta.SeznamMestObrazovka

/**
 * Hlavní navigační graf aplikace MeteoDeník se dvěma typově bezpečnými destinacemi.
 */
@Composable
fun MeteoDenikNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Seznam,
        modifier = modifier
    ) {
        composable<Seznam> {
            SeznamMestObrazovka(
                onMestoKliknuto = { id ->
                    navController.navigate(Detail(mestoId = id)) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<Detail> {
            DetailObrazovka(
                onZpet = { navController.popBackStack() }
            )
        }
    }
}
