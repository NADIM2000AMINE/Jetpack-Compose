package com.example.estiamapp.ui.screens

import android.Manifest
import android.os.Build
import androidx.annotation.StringRes
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Theaters
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.estiamapp.Greeting
import com.example.estiamapp.R
import com.example.estiamapp.notifications.NotificationHelper
import com.example.estiamapp.ui.auth.AuthViewModel
import com.example.estiamapp.ui.auth.RequireAuth
import com.example.estiamapp.ui.components.AppSnackbarButton
import com.example.estiamapp.ui.components.AppToastButton
import com.example.estiamapp.ui.components.AppTopBar
import com.example.estiamapp.ui.components.LanguageDropdown
import com.example.estiamapp.ui.theme.EstiamAppTheme
import com.example.estiamapp.work.enqueueOneTimeAfter10Sec
import com.example.estiamapp.work.enqueueOneTimeWifiCharging
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.estiamapp.ui.movies.MovieListRoute
import androidx.compose.ui.text.style.TextAlign
import com.example.estiamapp.ui.screens.UserInfoScreen
import androidx.compose.runtime.LaunchedEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val vm: AuthViewModel = viewModel()
    val isAuthenticated by vm.isAuthenticated.collectAsState() // 👈 L'ÉTAT D'AUTH
    val snackbarHostState = remember { SnackbarHostState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = AppDestination.fromRoute(backStackEntry?.destination?.route)

    val bottomDestinations = remember(isAuthenticated) {
        if (isAuthenticated) {
            listOf(
                AppDestination.Home,
                AppDestination.Movies ,
                AppDestination.UserInfo,
            )
        } else {
            emptyList()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (isAuthenticated) {
                AppTopBar(
                    title = stringResource(id = currentDestination.titleRes),
                    actions = {
                        IconButton(
                            onClick = {
                                navController.navigate(AppDestination.Settings.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            enabled = currentDestination != AppDestination.Settings
                        ) {
                            Icon(
                                imageVector = AppDestination.Settings.icon,
                                contentDescription = stringResource(id = R.string.settings_action_description)
                            )
                        }
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isAuthenticated) {
                NavigationBar {
                    bottomDestinations.forEach { destination ->
                        NavigationBarItem(
                            selected = currentDestination.route == destination.route,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = stringResource(id = destination.labelRes)
                                )
                            },
                            label = { Text(text = stringResource(id = destination.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            // 👇 CORRECTION 1 : La destination de départ est STABLE (ne change pas)
            startDestination = AppDestination.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(AppDestination.Home.route) {
                HomeScreen() // L'écran "Welcome"
            }

            // 👇 L'écran UserInfo (l'original, l'autre a été supprimé)
            composable(AppDestination.UserInfo.route) {
                RequireAuth(navController) {
                    UserInfoScreen(vm = vm)
                }
            }

            composable(AppDestination.Products.route) {
                RequireAuth(navController) {
                    ProductsScreen()
                }
            }
            composable(AppDestination.Users.route) {
                RequireAuth(navController) {
                    UsersScreen()
                }
            }
            composable(AppDestination.DbUsers.route) {
                RequireAuth(navController) {
                    UsersDbScreen()
                }
            }
            composable(AppDestination.Settings.route) {
                RequireAuth(navController) {
                    SettingsScreen()
                }
            }

            composable("login") {
                LoginRoute(
                    onNavigateRegister = { navController.navigate("register") },
                    onLoggedIn = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable("movies") {
                MovieListRoute(vm = hiltViewModel())
            }


            composable("register") {
                RegisterScreen(
                    onNavigateLogin = { navController.navigate("login")},
                    onRegistered = {
                        navController.navigate(AppDestination.Home.route) {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            // ❌ L'ERREUR ÉTAIT ICI (Doublon de AppDestination.UserInfo.route)
            // Je l'ai supprimée.
        }

        // 👇 CORRECTION 2 : Gère la redirection au lieu de changer startDestination
        LaunchedEffect(isAuthenticated, navController) {
            if (!isAuthenticated) {
                // Si l'utilisateur n'est pas connecté,
                // on le redirige vers "login" et on efface l'historique de navigation.
                navController.navigate("login") {
                    popUpTo(navController.graph.id) {
                        inclusive = true
                    }
                }
            }
        }
    }
}

// ... (le reste de votre fichier : HomeScreen, DebugScreen, NotificationSection, Preview, AppDestination...)
// ...

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp), // J'ai augmenté le padding pour un look plus centré
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector = Icons.Filled.Theaters, // Une icône de cinéma/théâtre
            contentDescription = "Icône de film",
            modifier = Modifier.size(120.dp),
            tint = MaterialTheme.colorScheme.primary // Utilise la couleur principale de votre thème
        )

        Spacer(modifier = Modifier.height(24.dp))


        Text(
            text = "Welcome !",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))


        Text(
            text = "Here you can manage your Movies.",
            style = MaterialTheme.typography.titleMedium, // Un style de sous-titre
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant // Une couleur légèrement plus douce
        )
    }
}

@Composable
private fun DebugScreen(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Greeting(name = Build.BRAND)

        AppToastButton(
            label = "Display Toast",
            message = "Toast works!!!"
        )

        AppSnackbarButton(
            snackbarHostState = snackbarHostState,
            label = "Display Snackbar",
            message = "Snackbar works!!",
            actionLabel = "Confirm"
        )

        NotificationSection()

        LanguageDropdown()

        Button(
            onClick = { enqueueOneTimeAfter10Sec(context) }
        ) {
            Text("One Time Action - 10 sec")
        }

        Button(
            onClick = { enqueueOneTimeWifiCharging(context) }
        ) {
            Text("Action - Wifi & Charging")
        }
    }
}

@Composable
fun NotificationSection() {
    val context = LocalContext.current

    var hasPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PermissionChecker.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    Button(
        onClick = {
            if (Build.VERSION.SDK_INT >= 33 && !hasPermission) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                NotificationHelper.show(
                    context,
                    title = "Test event",
                    message = "This is a notification"
                )
            }
        }
    ) {
        Text("Send notification")
    }
}

@Preview(
    showBackground = true,
    name = "Phone - Light",
    device = Devices.PHONE,
    locale = "fr"
)
@Composable
fun MainScreenPreview() {
    EstiamAppTheme {
        MainScreen()
    }
}



private sealed class AppDestination(
    val route: String,
    @StringRes val titleRes: Int,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    data object Home : AppDestination(
        route = "home",
        titleRes = R.string.main_title,
        labelRes = R.string.main_tab,
        icon = Icons.Filled.Home
    )


    data object Products : AppDestination(
        route = "products",
        titleRes = R.string.products_title,
        labelRes = R.string.products_tab,
        icon = Icons.Filled.ShoppingCart
    )

    data object Movies : AppDestination(
        route = "movies",
        titleRes = R.string.movies_title,
        labelRes = R.string.movies_tab,
        icon = Icons.Filled.Movie
    )



    data object Users : AppDestination(
        route = "users",
        titleRes = R.string.users_title,
        labelRes = R.string.users_tab,
        icon = Icons.Filled.Group
    )

    data object DbUsers : AppDestination(
        route = "dbUsers",
        titleRes = R.string.users_db_title,
        labelRes = R.string.users_db_tab,
        icon = Icons.Filled.Group
    )

    data object Settings : AppDestination(
        route = "settings",
        titleRes = R.string.settings_title,
        labelRes = R.string.settings_title,
        icon = Icons.Filled.Settings
    )

    data object UserInfo : AppDestination(
        route = "userInfo",
        titleRes = R.string.user_info_title,
        labelRes = R.string.user_info_tab,
        icon = Icons.Filled.Group
    )


    companion object {
        fun fromRoute(route: String?): AppDestination = when (route) {
            Home.route -> Home
            Products.route -> Products
            Movies.route -> Movies
            UserInfo.route -> UserInfo
            Users.route -> Users
            DbUsers.route -> DbUsers
            Settings.route -> Settings
            else -> Home
        }
    }
}