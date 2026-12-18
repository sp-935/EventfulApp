/* EventsViewModel is a ViewModel activity that makes tasks possible like
    - Getting events from the database
    - Storing the current user & favorites (for the session)
    - Allows the user to favorite events
    - Organizes the events in chronological order
    - Look up events, hosts, and tags
    - Filter events based on user input
    - Add events to the database
    - And other formatting/helper functions
*/
package com.example.eventful

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventful.data.Datasource
import com.example.eventful.events.EventItem
import com.example.eventful.ui.User
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/* The EventsViewModel is divided into 3 sections:
    1. Functionality
    2. Formatting
    3. Filtering
*/
class EventsViewModel : ViewModel() {
// FUNCTIONALITY FUNCTIONS

    // Gets the current user (if assigned any)
    var currentUser by mutableStateOf<User?>(User())

    // Loads the events from the datasource when the ViewModel is initialized
    init {
        viewModelScope.launch {
            try {
                println("!!!! About to load events")
                val loadedEvents = Datasource().loadEvents()

                _events.clear()
                _events.addAll(loadedEvents)
                updateEventFavorites() // Apply favorites once events are loaded

                println("!!!! Loaded ${loadedEvents.size} events")
            } catch (e: Exception) {
                println("!!!! ERROR LOADING EVENTS")
                e.printStackTrace()
            }
        }
    }

    // Checks if the user's credentials are valid
    suspend fun validateUser(
        username: String,
        password: String
    ): User? {
        return Datasource().validateUser(username, password)
    }

    // Logs in the user and loads their favorites
    fun login(
        context: Context,
        username: String,
        password: String,
        onSuccess: () -> Unit,
        onError: () -> Unit
    ) {
        viewModelScope.launch {
            // Validates the user's credentials
            val user = validateUser(username, password)

            // If the user is not null...
            if (user != null) {
                // Updates current user and load their favorites
                currentUser = user
                loadUserFavorites(context, user.id)

                // Adds the log in to SharedPreferences (to allow for auto-login)
                val sharedPreferences = context.getSharedPreferences("EventfulPrefs", Context.MODE_PRIVATE)
                sharedPreferences.edit()
                    .putInt("logged_in_user_id", user.id)
                    .putString("logged_in_username", user.username)
                    .apply()

                // Notify the UI to navigate
                onSuccess()
            } else {
                // Notify the UI to show the invalid credentials error
                onError()
            }
        }
    }

    // The (private) mutable list of events
    private val _events = mutableStateListOf<EventItem>()
        // Establishes the public list, making it uneditable for the user under normal circumstances

    // The (private) mutable list of user favorites
    private val _userFavorites = mutableStateOf<List<Int>>(emptyList())
        // Establishes the public, uneditable list
    var userFavorites: List<Int>
        // Gets the private list (adds .value to return list properly)
        get() = _userFavorites.value

        // When the favorites list is updated...
        set(value) {
            // Updates the database favorites
            _userFavorites.value = value

            // Calls the update function to update the UI
            updateEventFavorites()
        }

        // Loads the user's favorites from the database using the user's ID (used in onCreate)
    fun loadUserFavorites(
            context: Context,
            userId: Int
    ) {
        // If the user ID is invalid, returns an empty list
        if (userId <= 0) {
            userFavorites = emptyList()
            return
        }

        // If the user ID is valid...
        // Loads favorites locally from SharedPreferences using a string
        val prefs = context.getSharedPreferences("EventfulPrefs", Context.MODE_PRIVATE)
        val cachedFavsString = prefs.getString("user_favorites_$userId", null)
        if (!cachedFavsString.isNullOrBlank()) {
            // Splits the string into a list of IDs
            val cachedIds = cachedFavsString.split(",").mapNotNull { it.trim().toIntOrNull() }
            // From SharedPreferences, updates the user's favorites
            userFavorites = cachedIds
        }

        // Fetches the favorites from the server and syncs them with the localized favorites
        viewModelScope.launch {
            try {
                // Gets the user favorites from the server
                val serverFavs = Datasource().getUserFavorites(userId)

                // If the user favorites are not empty
                if (serverFavs.isNotEmpty() || cachedFavsString == null) {
                    // Updates the user's favorites using the server favorites
                    userFavorites = serverFavs
                    prefs.edit().putString("user_favorites_$userId", serverFavs.joinToString(",")).apply()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Standard overload
    fun loadUserFavorites(
        userId: Int
    ) {
        // If the user ID is invalid, returns an empty list
        if (userId <= 0) {
            userFavorites = emptyList()
            return
        }

        // Fetches the favorites from the server and syncs them with the localized favorites
        viewModelScope.launch {
            try {
                // Gets the user favorites from the server
                val favs = Datasource().getUserFavorites(userId)

                // Updates the user's favorites using the server favorites
                userFavorites = favs
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Toggles favorite status of event by first grabbing the Event object
    fun toggleFavorite(event: EventItem) {
        // Then runs the function by getting the event's ID
        toggleFavorite(event.id)
    }

    // Updates every event item in the list of events based on the list of favorite IDs
    fun updateEventFavorites() {
        // For each event in the list...
        for (i in _events.indices) {
            val event = _events[i]

            // Check if the event is in the user's favorites
            val isFav = userFavorites.contains(event.id)

            // If the favorite status has changed, update the event
            if (event.favorite != isFav) {
                _events[i] = event.copy(favorite = isFav)
            }
        }
    }

    // Toggles favorite status of event by ID
    fun toggleFavorite(eventId: Int) {
        // Gets the current list of favorites
        val currentFavs = userFavorites.toMutableList()

        // If the event is already a favorite, removes it from the list
        if (currentFavs.contains(eventId)) {
            currentFavs.remove(eventId)
        } else {
            // Otherwise, adds it to the list
            currentFavs.add(eventId)
        }
        // Updates the user's favorites with the new list
        userFavorites = currentFavs

        // Gets the current user
        val user = currentUser
        // If the user is valid, adds the event's ID to the favorite database
        if (user != null && user.id != 0) {
            viewModelScope.launch {
                Datasource().saveUserFavorites(user.id, currentFavs)
            }
        }
    }

// FORMAT FUNCTIONS

    // Filters for upcoming events (today and future) sorted by today's date
    fun getUpcomingEvents(): List<EventItem> {
        // Gets today's date
        val today = getTodayDateString()

        // Filters the events happening today and future
        return _events.filter { it.date >= today }.sortedBy { it.date }
    }

    // Using the event's date, returns a reformatted string
    fun convertDate(dateStr: String): String {
        return try {
            // Sets the input format to YYYY-MM-DD (matches database)
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

            // Sets the output format to Month DD, YYYY (more pleasing format)
            val outputFormat = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault())

            // Parses the date string into the input date format
            val parsedDate = inputFormat.parse(dateStr)

            // As long as the parsed date is valid, returns the formatted date
            // otherwise returns the original date string
            if (parsedDate != null) outputFormat.format(parsedDate) else dateStr
        } catch (e: Exception) {
            // If the date cannot be parsed, returns the original date string
            dateStr
        }
    }

    // Converts the time into XX:XX AM/PM format
    fun convertTime(timeStr: String): String {
        return try {
            // Sets the input format to HH:MM (or HH:MM:SS if it uses seconds)
            val inputPattern = if (timeStr.length > 5) "HH:mm:ss" else "HH:mm"
            val inputFormat = SimpleDateFormat(inputPattern, Locale.getDefault())

            // Sets the output format to XX:XX AM/PM
            val outputFormat = SimpleDateFormat("h:mm a", Locale.getDefault())

            // Parses the time string into the input time format
            val parsedTime = inputFormat.parse(timeStr)

            // As long as the parsed date is valid, returns the formatted time
            // otherwise returns the original time string
            if (parsedTime != null) outputFormat.format(parsedTime) else timeStr
        } catch (e: Exception) {
            // If the time cannot be parsed, returns the original time string
            timeStr
        }
    }

    // This function would be replaced in future versions with a database call (hence the hardcoding)
    // But, for now, this function replaces all host IDs with host names
    fun getHostName(id: Int): String {
        val hostName = when (id) {
            1 -> "event_organizer"
            2 -> "jane_doe"
            3 -> "john_smith"
            4 -> "susan_lee"
            5 -> "frankie_fan"
            6 -> "student_club"
            else -> "Unknown Host"
        }
        return hostName
    }

// FILTER FUNCTIONS

    // Looks up events by ID and returns the eventItem
    fun getEventByID(id: Int): EventItem? {
        // Searches the event list and finds the event with the matching ID
        return _events.find { it.id == id }
    }

    // Returns a list of all tags in the event list with no duplicates
    fun getTags(): List<String> {
        // Searches the events list
        return _events
            // Loops through every event and extracts its tags list (into Strings)
            .flatMap { it.tags }
            // Removes any whitespace from the tags
            .map { it.trim() }
            // Filters out any empty tags
            .filter { it.isNotBlank() }
            // Removes any duplicates
            .distinct()
            // Sorts the tags alphabetically
            .sorted()
    }

        // Returns a list of all hosts in the event list with no duplicates
        fun getHosts(): List<String> {
            // Searches the events list
            return _events
                // For each event in the list, get the host name
                .map { event ->
                    // As long as the host ID is not null, get the host name
                    val hostId = event.host.toIntOrNull()
                    if (hostId != null) {
                        getHostName(hostId)
                    } else {
                        // Removes any whitespace from the host name
                        event.host.trim()
                    }
                }
                // Removes all empty host names
                .filter { it.isNotBlank() }
                // Removes any duplicates
                .distinct()
                // Sorts the hosts alphabetically
                .sorted()
        }

    // Gets today's date in "yyyy-MM-dd" format (matches event date format)
    private fun getTodayDateString(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    // Filters through and returns the event list based on the user's input
    fun filterEvents(
        name: String,
        favorite: Boolean,
        host: String,
        tag: String
    ): List<EventItem> {
        // Returns a list of upcoming events
        return getUpcomingEvents().filter { event ->
            // If the name is blank, all events will be displayed
            // Otherwise, only events that include user's search input will be displayed
            val matchesName = name.isBlank() || event.name.contains(name, ignoreCase = true)

            // If favorite is true, only includes events that are favorited by the user
            // Otherwise includes all events
            val matchesFavorite = !favorite || event.favorite

            // Looks up the host name and compares it to the user's input
            val resolvedHost = event.host.toIntOrNull()?.let { getHostName(it) } ?: event.host.trim()
            // If the host is blank, all events will be displayed
            // Otherwise, only events that include user's search input will be displayed
            val matchesHost = host.isBlank() || host.equals("Host", ignoreCase = true) ||
                    resolvedHost.equals(host, ignoreCase = true)

            // If the tag is blank, all events will be displayed
            // Otherwise, only events that include user's search input will be displayed
            val matchesTag = tag.isBlank() || tag == "Select a tag" || event.tags.any {
                it.equals(
                    tag,
                    ignoreCase = true
                )
            }

            // Returns all events that satisfy the conditions
            matchesName && matchesFavorite && matchesHost && matchesTag
        }
    }

    // Adds a new event to the events database using all the components that make an event
        // (name, date, time, host, location, description, tags)
    fun addEvent(
        name: String,
        date: String,
        time: String,
        host: String,
        location: String,
        description: String,
        tags: Set<String>
    ) {
        // If any values are blank, assigns a default value
        val finalName = name.ifBlank { "Untitled Event" }
        val finalDate = date.ifBlank { getTodayDateString() }
        val finalTime = time.ifBlank { "12:00" }
        val finalHost = host.ifBlank { "Unknown Host" }
        val finalLocation = location
        val finalDescription = description
        val tagList = tags.toList()

        viewModelScope.launch {
            // Send request to server using saveEvent.php
            val success = Datasource().saveEvent(
                name = finalName,
                date = finalDate,
                time = finalTime,
                host = finalHost,
                location = finalLocation,
                description = finalDescription,
                tags = tagList
            )
            println("Event save success: $success")

            // Generates a unique ID (increment highest existing ID)
            val nextId = (_events.maxOfOrNull { it.id } ?: 0) + 1

            // Creates a new event object
            val newEvent = EventItem(
                id = nextId,
                name = finalName,
                date = finalDate,
                time = finalTime,
                host = finalHost,
                location = finalLocation,
                description = finalDescription,
                tags = tagList,
                imgUrl = "",
                imgDescription = "Event image"
            )

            // Adds event to the list
            _events.add(newEvent)
        }
    }
}