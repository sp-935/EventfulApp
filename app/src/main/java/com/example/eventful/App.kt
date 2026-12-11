package com.example.eventful

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.eventful.ui.EventDetailScreen
import com.example.eventful.ui.EventsListScreen
import com.example.eventful.ui.FilterOptionScreen

@Composable
fun App() {
    // Creates a navigation controller and establishes the viewmodel
    val navController = rememberNavController()
    val viewModel: EventsViewModel = viewModel()

    // NavHost sets the event list screen as the first activity
    NavHost(
        navController = navController,
        startDestination = "event-list"
    ) {
        navigationGraph(
            navController = navController,
            viewModel = viewModel
        )
    }
}

fun NavGraphBuilder.navigationGraph(
    navController: NavHostController,
    viewModel: EventsViewModel
) {
    // For the event list, all it needs is the viewmodel and the navigation controller
    composable("event-list") {
        EventsListScreen(
            viewModel = viewModel,
            navController = navController
        )
    }

    // The event detail will need the event ID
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

    composable("filter-opt") {
        FilterOptionScreen(
            navController = navController
        )
    }
}