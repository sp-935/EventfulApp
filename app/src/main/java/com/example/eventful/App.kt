/* App is a navigation/Model activity that
    makes navigation & data transfer between screens possible
*/
package com.example.eventful

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eventful.ui.EventDetailScreen
import com.example.eventful.ui.EventsListScreen
import com.example.eventful.ui.FilterOptionScreen
import com.example.eventful.ui.FilteredScreen
import com.example.eventful.ui.LogInScreen
import com.example.eventful.ui.NewEventScreen

// Sets up the navigation for the app with the app's viewModel
// It must be told if a user is logged in or not
// It will also utilize the ViewModel to pass data between screens
@Composable
fun App(
    loggedIn: Boolean = false,
    viewModel: EventsViewModel = viewModel()
) {
    // Creates a navigation controller
    val navController = rememberNavController()

    // NavHost sets the login screen as the first activity
    // Unless a user has already been logged in
    NavHost(
        navController = navController,
        startDestination = if (loggedIn) "event-list" else "login"
    ) {
        navigationGraph(
            navController = navController,
            viewModel = viewModel
        )
    }
}

// Sets the destinations (activities) of the NavHost
// Which will pass navController and viewModel to the activities
fun NavGraphBuilder.navigationGraph(
    navController: NavHostController,
    viewModel: EventsViewModel
) {
    // Each screen will require viewModel and navController to be passed as parameters

    // Log in screen
    composable("login") {
        LogInScreen(
            viewModel = viewModel,
            navController = navController
        )
    }

    // Event list screen
    composable("event-list") {
        EventsListScreen(
            viewModel = viewModel,
            navController = navController
        )
    }

    // The event detail screen will need the event ID to display its details
    composable("event-detail/{eventID}") { entry ->
        // With the event ID, the event is looked up from the viewmodel
        val eventId = entry.arguments?.getString("eventID")?.toIntOrNull()
        val event = eventId?.let { id -> viewModel.getEventByID(id) }

        // And is passed to the details screen
        if (event != null) {
            EventDetailScreen(
                event = event,
                onFavoriteClick = { viewModel.toggleFavorite(event) },
                navController = navController
            )
        }
    }

    // Filter options screen
    composable("filter-opt") {
        FilterOptionScreen(
            viewModel = viewModel, // <-- Pass shared viewModel
            navController = navController
        )
    }

    // The filtered screen will need the name, favorite, host, and tag from the filter options
    composable("filter-results/{name}/{favorite}/{host}/{tag}") {
        val name = it.arguments?.getString("name") ?: ""
        val favoriteString = it.arguments?.getString("favorite") ?: "False"
        val host = it.arguments?.getString("host") ?: ""
        val tag = it.arguments?.getString("tag") ?: ""

        FilteredScreen(
            name = name,
            favorite = favoriteString.toBoolean(),
            host = host,
            tag = tag,
            viewModel = viewModel,
            navController = navController
        )
    }

    // New event screen
    composable("new-event"){
        NewEventScreen(
            navController = navController,
            viewModel = viewModel
        )
    }
}