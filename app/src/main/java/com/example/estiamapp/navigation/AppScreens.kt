sealed class AppScreens(val route: String) {
    // Graphique d'authentification
    object AuthGraph : AppScreens("auth_graph")
    object LoginScreen : AppScreens("login_screen")
    object RegisterScreen : AppScreens("register_screen")

    // Graphique principal (après connexion)
    object MainGraph : AppScreens("main_graph")
    object HomeScreen : AppScreens("home_screen") // Ex: Écran d'accueil
    object ApiListScreen : AppScreens("api_list_screen") // Ex: "Products" du sujet
    object LocalDataScreen : AppScreens("local_data_screen") // Ex: "Users" ou "Notes" (Room)
    object SettingsScreen : AppScreens("settings_screen") // Ex: "Settings"
}