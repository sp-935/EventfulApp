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

@Composable
fun App() {
    val navController = rememberNavController()
    val viewModel: EventsViewModel = viewModel()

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
    composable("event-list") {
        EventsListScreen(
            viewModel = viewModel,
            navController = navController
        )
    }

    composable("event-detail/{eventID}") { entry ->
        val eventId = entry.arguments?.getString("eventID")?.toIntOrNull()
        val event = eventId?.let { id -> viewModel.getEventByID(id) }

        if (event != null) {
            EventDetailScreen(
                event = event,
                onFavoriteClick = { viewModel.toggleFavorite(event) },
                navController = navController
            )
        }
    }
}