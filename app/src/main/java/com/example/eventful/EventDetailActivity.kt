package com.example.eventful

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.eventful.events.EventItem

// Creates the detail activity, which extends ComponentActivity
class EventDetailActivity : ComponentActivity() {
    // Creates a constant
    // which acts as the shared variable between the event list and event detail activities
    companion object {
        // This constant is an event object
        const val EVENT = "EVENT"
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Gets the event object from the intent
        val event = intent.getSerializableExtra(EVENT) as EventItem

        setContent {
            // Sets the favoritable status of the event object based on the event's favorite variable
            var isFavorite by remember { mutableStateOf(event.favorite) }

            // As seen in EventsListScreen,
            // this variable sets the icon of the button based on its favorited status
            val setIcon = when (isFavorite) {
                true -> R.drawable.favorite_full
                false -> R.drawable.favorite_empty
            }
            // This variable sets the border of the button based on its favorited status
            val setBorder = when (isFavorite) {
                // The color matches the icon or is black
                true -> Color(0xFFFCA9BF)
                false -> Color.Black
            }

            Scaffold(
                // Creates a top app bar displaying the event's name
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = stringResource(event.name),
                                fontWeight = FontWeight.Bold,
                                fontSize = 25.sp
                            )
                        },
                        actions = {
                            // Also creates the favorite button
                            IconButton(
                                onClick = {
                                    // When clicked, it toggles the favorited status
                                    // and applies it to the event's variable
                                    isFavorite = !isFavorite
                                    event.favorite = isFavorite
                                },
                                // Some code to make the button circular
                                modifier = Modifier
                                    .padding(2.dp)
                                    .size(50.dp)
                                    .border(
                                        width = 1.dp,
                                        color = setBorder,
                                        shape = CircleShape
                                    )
                            ) {
                                // Sets the icon based on the setIcon variable as determined by favorited status
                                Icon(
                                    painter = painterResource(setIcon),
                                    contentDescription = stringResource(R.string.favorite),
                                    tint = setBorder
                                )
                            }
                        }
                    )
                }
            ) { innerPadding ->
                // Creates the rest of the event detail screen
                EventDetailScreen(
                    event = event,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

// Creates the GUI elements that display the event's information
// Taking in the event object as a parameter
    // and a modifier to utilize the padding
@Composable
fun EventDetailScreen(
    event: EventItem,
    modifier: Modifier = Modifier
) {
    // Creates a scrollable column of the event's information
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            // Utilitzes the same image as the placeholder
                // May update this in the future to display separate images?
            Image(
                painter = painterResource(event.imageResourceId),
                contentDescription = stringResource(event.imgDescription),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
        }
        // Adds a series of text boxes detailing the event's information
        item {
            // This textbox displays the event's host
                // May make this textbox clickable in the future to lead to the events list
                // and filter by host
            Text(
                text = stringResource(event.host),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(
                        start = 16.dp,
                        top = 16.dp,
                        end = 16.dp,
                        bottom = 4.dp
                    )
            )
            // This one displays the event's date, time, and location
            Text(
                text = stringResource(event.date),
                fontSize = 20.sp,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )
            Text(
                text = stringResource(event.time),
                fontSize = 20.sp,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )
            // May make this textbox clickable in the future to lead to the map screen
            Text(
                text = stringResource(event.location),
                fontSize = 20.sp,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )

            // Adds a spacer between the basic content and the description
            Spacer(modifier = Modifier.height(16.dp))

            // The two textboxes go over the event's description
            Text(
                text = stringResource(R.string.description),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )
            Text(
                text = stringResource(event.description),
                fontSize = 20.sp,
                color = Color.Gray,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )

            // Another spacer, to separate the description from the tags
            Spacer(modifier = Modifier.height(16.dp))

            // The textbox displays the event's tags label
            Text(
                text = stringResource(R.string.tags),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(
                        horizontal = 16.dp,
                        vertical = 4.dp
                    )
            )
        }

        // Adds one final item separately to the lazy column
        item {
            // This row is intended to be scrollable, for events with many tags
                // May make the tags clickable in the future to lead back to the events list
                // and filter by selected tag
            LazyRow(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
            ) {
                items(event.tags.size) { index ->
                    Card(shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(4.dp)
                    ) {
                        Text(
                            text = stringResource(event.tags[index]),
                            modifier = Modifier
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp
                                )
                        )
                    }
                }
            }
        }
    }
}