/* EventListActivity is a View activity that makes tasks possible like
    - Viewing the list of events'
    - Navigating to the new event, filter, and event detail screens
    - Logging out of the current user session
*/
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
    modifier: Modifier = Modifier,
    viewModel: EventsViewModel,
    navController: NavController = rememberNavController()
) {
    // Variables to store context and dropdown expansion state (for log out)
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Scaffold(
        // Creates a top bar with the user's name and navigation icons
        containerColor = Color.LightGray,
        topBar = {
            TopAppBar(
                title = {
                    // Creates a text box displaying the current user's username
                    // If pressed, prompts a dropdown menu to log out
                    Box {
                        TextButton(
                            onClick = { expanded = true }
                        ) {
                            Text(
                                // Since a user will always be logged in here, the username is not null
                                text = viewModel.currentUser!!.username,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                        DropdownMenu(
                            // Allows opening and closing of the dropdown menu
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            containerColor = Color.White
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.log_out)) },
                                // When the "log out" text is clicked...
                                onClick = {
                                    // Closes the menu
                                    expanded = false

                                    // Clears SharedPreferences
                                    val sharedPreferences = context.getSharedPreferences("EventfulPrefs", android.content.Context.MODE_PRIVATE)
                                    sharedPreferences.edit().clear().apply()

                                    // Navigate to log in screen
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
                    // A button to add a new event
                    IconButton(
                        onClick = {
                            navController.navigate("new-event")
                        }) {
                        Text(
                            text = "+",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }

                    // A button to filter events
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
                // Allows the card to be toggled for favorite status
                // Allows the card to navigate to the details screen based on the clicked event's ID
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
// Additionally accepts a parameter that describes what happens when the card is pressed
// Uses the viewModel for formatting conversions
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
            // Runs the lambda from the parameter
            onEventClick(event.id)
        },
        // Adds a shadow to the card
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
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

            // Displays the event's name, date, time, and location in a column
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .padding(vertical = 8.dp)
            ){
                // Since the name is given emphasis, it is displayed in bold
                Text(
                    text = event.name,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    fontSize = 20.sp
                )

                // Creates another column, gives more spacing between name and the other information
                Column() {
                    SmallText(viewModel.convertDate(event.date))

                    SmallText(viewModel.convertTime(event.time))

                    SmallText(event.location)
                }
            }


        }
    }
}

// This function is used to display text in smaller size and to avoid repetition
@Composable
fun SmallText(
    text: String
) {
    Text(
        text = text,
        fontSize = 16.sp,
        color = Color.DarkGray
    )
}