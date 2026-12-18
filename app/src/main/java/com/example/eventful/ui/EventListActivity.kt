package com.example.eventful.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.eventful.EventsViewModel
import com.example.eventful.R
import com.example.eventful.events.EventItem

// Creates a list of events based on the events in the viewModel given in the parameter
// It also stores the navigation controller to travel from list to details screen
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventsListScreen(
    viewModel: EventsViewModel,
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    // Variables to store context and dropdown expansion state
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        // Creates a top bar
        // Currently just states the app's title
        // ...but this will be changed later to provide more functionality
        containerColor = Color.LightGray,
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        TextButton(
                            onClick = { expanded = true }
                        ) {
                            Text(
                                text = viewModel.currentUser!!.username,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Log out") },
                                onClick = {
                                    expanded = false
                                    // Clear preferences
                                    val sharedPreferences = context.getSharedPreferences("EventfulPrefs", android.content.Context.MODE_PRIVATE)
                                    sharedPreferences.edit().clear().apply()

                                    // Navigate to log in screen first
                                    navController.navigate("login") {
                                        popUpTo("event-list") { inclusive = true }
                                    }

                                    // Reset session data after navigation
                                    viewModel.currentUser = User()
                                    viewModel.userFavorites = emptyList()
                                }
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            // TODO: On click, navigates to add new event screen
                        }) {
                        Text(
                            text = "+",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }

                    IconButton(
                        onClick = {
                            // On click, navigates to filter screen
                            navController.navigate("filter-opt")
                        }) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = stringResource(R.string.search),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF51D3ED),
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Surface(
            color = Color.White,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Creates a scrollable list of events based on the events in the viewModel
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                // For each individual event, creates a card with the event's information
                items(viewModel.getUpcomingEvents()) { event ->
                    EventCard(
                        event = event,
                        onFavoriteClick = { viewModel.toggleFavorite(event) },
                        onEventClick = { eventId ->
                            navController.navigate("event-detail/$eventId")
                        }
                   )
                }
            }
        }
    }


}

// Creates a card for the event listed in the parameter
// Also takes in a parameter describing the function that occurs when the favorite button is pressed
@Composable
fun EventCard(
    event: EventItem,
    onFavoriteClick: () -> Unit,
    onEventClick: (Int) -> Unit,
    viewModel: EventsViewModel = viewModel()
) {
    // Creates a card GUI element for each event
    Card(
        // When the card is clicked...
        onClick = {
            onEventClick(event.id)
        },
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        Column{
            Box {
                // To incorporate the database image URL, it uses an async image
                AsyncImage(
                    // It uses the current context to load the image from the provided URL
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(event.imgUrl.ifBlank { null })
                        // If the image cannot be loaded, it will use a placeholder
                        .placeholder(R.drawable.background_placeholder)
                        .error(R.drawable.background_placeholder)
                        .crossfade(true)
                        .build(),
                    // If the description is blank, it will use the placeholder
                    contentDescription = event.imgDescription.ifBlank { "" },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

                // Overlays the favorite icon over the image in the upper-right corner
                IconButton(
                    // When clicked, it toggles the favorited status and applies it to the event's variable
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(50.dp)
                        .background(
                            color = Color.White,
                            shape = CircleShape
                        )
                        .align(Alignment.TopEnd)
                ) {
                    // Sets the icon as determined by favorited status
                    Icon(
                        painter = painterResource(
                            if (event.favorite) R.drawable.favorite_full
                            else R.drawable.favorite_empty
                        ),
                        contentDescription = stringResource(R.string.favorite),
                        tint =
                            if (event.favorite) Color(0xFFFCA9BF)
                            else Color.Black
                    )
                }
            }

            // Displays the event's name, date, time, and location
            Text(
                text = event.name,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(top = 8.dp)
            )

            Text(
                text = viewModel.convertDate(event.date),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
            )
            Text(
                text = viewModel.convertTime(event.time),
                modifier = Modifier
                    .padding(horizontal = 8.dp)
            )

            Text(
                text = event.location,
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .padding(bottom = 4.dp)
            )
        }
    }
}