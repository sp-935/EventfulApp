/* EventDetailScreen is a View activity that makes tasks possible like
    - Showing the information of an event
    - Allowing filtering of events by host or tag
 */
package com.example.eventful.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.eventful.EventsViewModel
import com.example.eventful.R
import com.example.eventful.events.EventItem

// This screen displays the details of an event based on the event object
// It will also need a lambda for clicking the favorite button on this screen
// And a navController for navigation to the previous screen
// And a viewModel for formatting conversions
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    event: EventItem,
    modifier: Modifier = Modifier,
    onFavoriteClick: () -> Unit = {},
    navController: NavController,
    viewModel: EventsViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // The main text will display the event's name
                    Text(
                        text = event.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    // The back button will take the user back to the previous screen
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text(
                            text = "<",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    // The favorite button will toggle the event's favorite status
                    IconButton(
                        onClick = onFavoriteClick,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(44.dp)
                            .border(
                                width = 1.dp,
                                color = if (event.favorite) Color(0xFFFCA9BF) else Color.White,
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            painter = painterResource(
                                if (event.favorite) R.drawable.favorite_full
                                else R.drawable.favorite_empty
                            ),
                            contentDescription = stringResource(R.string.favorite),
                            tint = if (event.favorite) Color(0xFFFCA9BF) else Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF51D3ED),
                    titleContentColor = Color.White
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        // Creates a scrollable column to view all the event's details
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                // Uses the dedicated image for the event's detail screen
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
            }

            item {
                // Creates a column to display the primary and secondary details
                Column(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                ) {
                    // Displays primary details (host, date, time, location)
                    InfoText(
                        viewModel.getHostName(event.host.toInt()),
                        important = true,
                        // When clicked, navigates to filter screen to find all events by this host
                        onClick = {
                            navController.navigate(
                                "filter-results//false/${
                                    viewModel.getHostName(
                                        event.host.toInt()
                                    )
                                }/"
                            )
                        }
                    )
                    InfoText(viewModel.convertDate(event.date))
                    InfoText(viewModel.convertTime(event.time))
                    InfoText(event.location)

                    // A spacer to separate main details from extra details
                    Spacer(modifier = Modifier.height(16.dp))

                    // Displays the description and tags title
                    InfoText(
                        stringResource(R.string.description),
                        important = true
                    )
                    InfoText(event.description)

                    Spacer(modifier = Modifier.height(16.dp))

                    InfoText(
                        stringResource(R.string.tags),
                        important = true
                    )
                }
            }

            // Creates a scrollable row for the tags
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    items(event.tags.size) { index ->
                        // Creates a rounded card with a shadow for each tag
                        Card(
                            shape = RoundedCornerShape(4.dp),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 8.dp
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF51D3ED),
                                contentColor = Color.White
                            ),
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Text(
                                text = event.tags[index],
                                modifier = Modifier
                                    // When a tag card is clicked
                                    .clickable {
                                        // Navigates to filter screen to find all events with this tag
                                        navController.navigate(
                                            "filter-results//false//${event.tags[index]}"
                                        )
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// A composable function to easily create text with formatting
// Takes in string to display, "importance" (bold) and a lambda for clicking (if applicable)
@Composable
fun InfoText(
    text: String,
    important: Boolean = false,
    onClick: (() -> Unit)? = null
){
    Text(
        text = text,
        fontSize = if (important) 20.sp else 16.sp,
        fontWeight = if (important) FontWeight.Bold else FontWeight.Normal,
        color = if (important) Color.Black else Color.DarkGray,
        modifier = Modifier
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            )
            .padding(vertical = 2.dp)
    )
}