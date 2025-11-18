package com.example.estiamapp.ui.movies

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.estiamapp.data.db.Movie
import com.example.estiamapp.data.db.MovieStatus
import com.example.estiamapp.ui.theme.EstiamAppTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun MovieListRoute(
    vm: MovieViewModel = hiltViewModel()
) {
    val watched by vm.watchedMovies.collectAsState()
    val watching by vm.watchingMovies.collectAsState()
    val toWatch by vm.toWatchMovies.collectAsState()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showRateDialogForMovie by remember { mutableStateOf<Movie?>(null) }

    LaunchedEffect(key1 = true) {
        vm.uiEvents.collectLatest { event ->
            when (event) {
                is MovieUiEvent.ShowRateSnackbar -> {
                    scope.launch {
                        val result = snackbarHostState.showSnackbar(
                            message = "Rate '${event.movie.title}' ?",
                            actionLabel = "Rate"
                        )
                        if (result == SnackbarResult.ActionPerformed) {
                            showRateDialogForMovie = event.movie
                        }
                    }
                }
            }
        }
    }

    MovieListScreen(
        watchedMovies = watched,
        watchingMovies = watching,
        toWatchMovies = toWatch,
        snackbarHostState = snackbarHostState,
        showRateDialog = showRateDialogForMovie,
        onDismissRateDialog = { showRateDialogForMovie = null },
        onRateItemClicked = { movie -> showRateDialogForMovie = movie },
        onAddMovie = { title, status ->
            vm.addMovie(title, status, context)
        },
        onRateMovie = { movie, rating ->
            vm.updateRating(movie, rating)
            showRateDialogForMovie = null // Ferme le dialogue après avoir noté
        },

        onDeleteMovie = { movie ->
            // 1. Suppression optimiste de l'UI et Room
            vm.deleteMovie(movie)

            // 2. Afficher le Snackbar "Annuler"
            scope.launch {
                val result = snackbarHostState.showSnackbar(
                    message = "${movie.title} Deleted",
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Long // Laisse le temps d'annuler
                )

                if (result == SnackbarResult.ActionPerformed) {

                    vm.undoDelete(movie)
                } else {

                    vm.confirmDelete(movie)
                }
            }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieListScreen(
    watchedMovies: List<Movie>,
    watchingMovies: List<Movie>,
    toWatchMovies: List<Movie>,
    snackbarHostState: SnackbarHostState,
    showRateDialog: Movie?,
    onDismissRateDialog: () -> Unit,
    onRateItemClicked: (Movie) -> Unit,
    onAddMovie: (String, MovieStatus) -> Unit,
    onRateMovie: (Movie, Int) -> Unit,
    onDeleteMovie: (Movie) -> Unit
) {
    var showAddDialogForStatus by remember { mutableStateOf<MovieStatus?>(null) }


    var selectedTabIndex by remember { mutableStateOf(0) }
    val tabs = listOf(
        "Watched" to MovieStatus.WATCHED,
        "Watching" to MovieStatus.WATCHING,
        "To Watch" to MovieStatus.TO_WATCH
    )


    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, (title, _) ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            val currentStatus = tabs[selectedTabIndex].second
            val currentList = when (currentStatus) {
                MovieStatus.WATCHED -> watchedMovies
                MovieStatus.WATCHING -> watchingMovies
                MovieStatus.TO_WATCH -> toWatchMovies
            }

            MovieTabContent(
                movies = currentList,
                status = currentStatus,
                onAddMovieClicked = { showAddDialogForStatus = it },
                onRateMovieClicked = onRateItemClicked,
                onDeleteMovieClicked = onDeleteMovie // 👈 CORRIGÉ : Il manquait ce paramètre
            )
        }
    }


    if (showAddDialogForStatus != null) {
        AddMovieDialog(
            status = showAddDialogForStatus!!,
            onDismiss = { showAddDialogForStatus = null },
            onAddMovie = { title ->
                onAddMovie(title, showAddDialogForStatus!!)
                showAddDialogForStatus = null
            }
        )
    }

    if (showRateDialog != null) {
        RateMovieDialog(
            movie = showRateDialog,
            onDismiss = onDismissRateDialog,
            onRateMovie = { rating ->
                onRateMovie(showRateDialog, rating)
            }
        )
    }
}

@Composable
fun MovieTabContent(
    movies: List<Movie>,
    status: MovieStatus,
    onAddMovieClicked: (MovieStatus) -> Unit,
    onRateMovieClicked: (Movie) -> Unit,
    onDeleteMovieClicked: (Movie) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = { onAddMovieClicked(status) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Movie to this List")
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(movies) { movie ->
                MovieItem(
                    movie = movie,
                    onRateClicked = { onRateMovieClicked(movie) },
                    onDeleteClicked = { onDeleteMovieClicked(movie) } // 👈 CORRIGÉ : Il manquait l'appel
                )
            }
        }
    }
}

@Composable
fun MovieItem(
    movie: Movie,
    onRateClicked: () -> Unit,
    onDeleteClicked: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = movie.title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (movie.status == MovieStatus.WATCHED) {
                Spacer(modifier = Modifier.width(8.dp)) // Un peu moins d'espace
                Text(
                    text = movie.rating?.toString()?.plus("/10") ?: "N/A",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp)) // Un peu moins d'espace
                Button(onClick = onRateClicked) {
                    Text("Rate")
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(onClick = onDeleteClicked) { // 👈 CORRIGÉ : 'onClick' fonctionne maintenant
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete Movie",
                    tint = Color.Red
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMovieDialog(
    status: MovieStatus,
    onDismiss: () -> Unit,
    onAddMovie: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Movie to '${status.name.lowercase()}'") },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Movie Title") },
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onAddMovie(title) },
                enabled = title.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateMovieDialog(
    movie: Movie,
    onDismiss: () -> Unit,
    onRateMovie: (Int) -> Unit
) {
    var rating by remember { mutableStateOf(movie.rating?.toString() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rate '${movie.title}'") },
        text = {
            OutlinedTextField(
                value = rating,
                onValueChange = {
                    if (it.isEmpty() || (it.all { char -> char.isDigit() } && (it.toIntOrNull() ?: 0) in 0..10)) {
                        rating = it
                    }
                },
                label = { Text("Rating (1-10)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        },
        confirmButton = {
            Button(
                onClick = { onRateMovie(rating.toIntOrNull() ?: 0) },
                enabled = rating.isNotBlank() && (rating.toIntOrNull() ?: 0) in 1..10
            ) {
                Text("Rate")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Preview(showBackground = true, name = "Écran principal des films")
@Composable
fun MovieListScreenPreview() {
    val fakeWatched = listOf(
        Movie(1, "Inception", MovieStatus.WATCHED, 9),
        Movie(2, "Dune", MovieStatus.WATCHED, 8)
    )
    val fakeWatching = listOf(
        Movie(3, "Shogun", MovieStatus.WATCHING)
    )
    val fakeToWatch = listOf(
        Movie(4, "Gladiator 2", MovieStatus.TO_WATCH)
    )

    EstiamAppTheme {
        MovieListScreen(
            watchedMovies = fakeWatched,
            watchingMovies = fakeWatching,
            toWatchMovies = fakeToWatch,
            snackbarHostState = remember { SnackbarHostState() },
            showRateDialog = null,
            onDismissRateDialog = {},
            onRateItemClicked = {},
            onAddMovie = { _, _ -> },
            onRateMovie = { _, _ -> },
            onDeleteMovie = {}

        )
    }
}