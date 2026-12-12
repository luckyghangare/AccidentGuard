package com.accidentguard.ui.components

import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun BottomNavigationBar(
    navController: NavController
) {
    UserBottomNavigation(navController = navController)
}
