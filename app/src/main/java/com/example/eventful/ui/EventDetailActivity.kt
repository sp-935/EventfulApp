package com.example.eventful.ui

import androidx.compose.foundation.border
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    event: EventItem,
    onFavoriteClick: () -> Unit = {},
    navController: NavController? = null,
    modifier: Modifier = Modifier,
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
                    if (navController != null) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Text(
                                text = "<",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                        }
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
                    contentDescription = event.imgDescription.ifBlank { stringResource(R.string.imgDesc_ph) },
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )
            }

            item {
                // Displays host, date, time, and location
                Text(
                    // TODO: On click, filter by host
                    // TODO: Convert host ID to host name
                    text = event.host,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 4.dp)
                )
                Text(
                    text = viewModel.convertDate(event.date),
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
                Text(
                    text = viewModel.convertTime(event.time),
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )
                Text(
                    text = event.location,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                )

                // A spacer to separate main details from extra details
                Spacer(modifier = Modifier.height(16.dp))

                // Displays the description and tags
                Text(
                    text = stringResource(R.string.description),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                Text(
                    text = event.description,
                    fontSize = 16.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.tags),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            // Creates a lazyRow for the tags
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    items(event.tags.size) { index ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.padding(4.dp)
                        ) {
                            Text(
                                // TODO: On click, filter by tag
                                text = event.tags[index],
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}