package com.accidentguard.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.accidentguard.R
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.BrandPurplePrimary
import com.accidentguard.ui.theme.TextMuted

data class BottomNavItem(
    val title: String,
    val route: String,
    val iconVector: ImageVector? = null,
    val iconDrawable: Int? = null
)

@Composable
fun BottomNavigationBar(navController: NavController) {
    val items = listOf(
        BottomNavItem(
            title = "Home",
            route = Screen.Dashboard.route,
            iconVector = Icons.Default.Home
        ),
        BottomNavItem(
            title = "Accident",
            route = Screen.EmergencyOverview.route,
            iconDrawable = R.drawable.ic_accident
        ),
        BottomNavItem(
            title = "Vehicles",
            route = Screen.MyVehicles.route,
            iconVector = Icons.Default.DirectionsCar
        ),
        BottomNavItem(
            title = "History",
            route = Screen.AccidentHistory.route,
            iconVector = Icons.Default.History
        ),
        BottomNavItem(
            title = "Profile",
            route = Screen.UserProfile.route,
            iconVector = Icons.Default.Person
        )
    )

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar(
        containerColor = Color.White,
        contentColor = BrandPurplePrimary,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val selected = when (item.route) {
                Screen.Dashboard.route -> currentRoute == Screen.Dashboard.route
                Screen.EmergencyOverview.route -> currentRoute in listOf(
                    Screen.EmergencyOverview.route,
                    Screen.CrashAlert.route,
                    Screen.EmergencyTimeline.route
                )
                Screen.MyVehicles.route -> currentRoute in listOf(
                    Screen.MyVehicles.route,
                    Screen.AddVehicle.route,
                    Screen.VehicleMonitoring.route
                )
                Screen.AccidentHistory.route -> currentRoute == Screen.AccidentHistory.route
                Screen.UserProfile.route -> currentRoute in listOf(
                    Screen.UserProfile.route,
                    Screen.Settings.route,
                    Screen.SecuritySettings.route
                )
                else -> currentRoute == item.route
            }

            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (item.route == Screen.Dashboard.route) {
                        if (currentRoute != Screen.Dashboard.route) {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Dashboard.route) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    } else if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Dashboard.route) {
                                saveState = false
                            }
                            launchSingleTop = true
                        }
                    }
                },
                icon = {
                    if (item.iconVector != null) {
                        Icon(
                            imageVector = item.iconVector,
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    } else if (item.iconDrawable != null) {
                        Icon(
                            painter = painterResource(id = item.iconDrawable),
                            contentDescription = item.title,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.title,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BrandPurplePrimary,
                    selectedTextColor = BrandPurplePrimary,
                    indicatorColor = BrandPurplePrimary.copy(alpha = 0.12f),
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                )
            )
        }
    }
}
