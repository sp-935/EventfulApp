package com.example.eventful

import android.R.attr.value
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

class EventsViewModel : ViewModel() {
    // FUNCTIONALITY FUNCTIONS

        // This variable contains the mutable list of events
    private val _events = mutableStateListOf<EventItem>()
        // This variable establishes the list, making it uneditable for the user
    val events: List<EventItem>
        get() = _events

        // This variable gets the current user (if assigned any)
    var currentUser by mutableStateOf<User?>(User())

    // Watch for changes to userFavorites and automatically update event favorite states
    private val _userFavorites = mutableStateOf<List<Int>>(emptyList())
    var userFavorites: List<Int>
        get() = _userFavorites.value
        set(value) {
            _userFavorites.value = value
            updateEventFavorites()
        }

    // Loads user favorites from the network datasource
    // Loads user favorites from local storage & server
    fun loadUserFavorites(context: Context, userId: Int) {
        if (userId <= 0) {
            userFavorites = emptyList()
            return
        }

        // 1. Load cached favorites locally for instant UI update
        val prefs = context.getSharedPreferences("EventfulPrefs", Context.MODE_PRIVATE)
        val cachedFavsString = prefs.getString("user_favorites_$userId", null)
        if (!cachedFavsString.isNullOrBlank()) {
            val cachedIds = cachedFavsString.split(",").mapNotNull { it.trim().toIntOrNull() }
            userFavorites = cachedIds
        }

        // 2. Fetch from server and sync
        viewModelScope.launch {
            try {
                val serverFavs = Datasource().getUserFavorites(userId)
                if (serverFavs.isNotEmpty() || cachedFavsString == null) {
                    userFavorites = serverFavs
                    prefs.edit().putString("user_favorites_$userId", serverFavs.joinToString(",")).apply()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Standard overload
    fun loadUserFavorites(userId: Int) {
        if (userId <= 0) {
            userFavorites = emptyList()
            return
        }
        viewModelScope.launch {
            try {
                val favs = Datasource().getUserFavorites(userId)
                userFavorites = favs
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Toggles favorite status, updates UI, caches locally, and saves to server
    fun toggleFavorite(event: EventItem) {
        toggleFavorite(event.id)
    }

    fun toggleFavorite(eventId: Int) {
        val currentFavs = userFavorites.toMutableList()
        if (currentFavs.contains(eventId)) {
            currentFavs.remove(eventId)
        } else {
            currentFavs.add(eventId)
        }
        userFavorites = currentFavs

        val user = currentUser
        if (user != null && user.id != 0) {
            viewModelScope.launch {
                Datasource().saveUserFavorites(user.id, currentFavs)
            }
        }
    }

    // This function will load the events from the datasource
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

    // Updates event item favorite states based on the list of favorite IDs
    fun updateEventFavorites() {
        for (i in _events.indices) {
            val event = _events[i]
            val isFav = userFavorites.contains(event.id)
            if (event.favorite != isFav) {
                _events[i] = event.copy(favorite = isFav)
            }
        }
    }

    // FORMAT FUNCTIONS

        // Filters for upcoming events (today and future) sorted by today's date
    fun getUpcomingEvents(): List<EventItem> {
        val today = getTodayDateString()
        return _events.filter { it.date >= today }.sortedBy { it.date }
    }

        // Filters for past events sorted newest to oldest
    fun getPastEvents(): List<EventItem> {
        val today = getTodayDateString()
        return _events.filter { it.date < today }.sortedByDescending { it.date }
    }

        // Filters for events happening today
    fun getTodayEvents(): List<EventItem> {
        val today = getTodayDateString()
        return _events.filter { it.date == today }
    }

        // Converts the date string into a Month DD, YYYY format
    fun convertDate(date: String): String {
        val day = date.substring(8, 10)
        val monthNum = date.substring(5, 7)
        val month = when (monthNum) {
            "01" -> "January"
            "02" -> "February"
            "03" -> "March"
            "04" -> "April"
            "05" -> "May"
            "06" -> "June"
            "07" -> "July"
            "08" -> "August"
            "09" -> "September"
            "10" -> "October"
            "11" -> "November"
            "12" -> "December"
            else -> "Invalid Month"
        }
        val year = date.substring(0, 4)

        return "$month $day, $year"
    }

        // Converts the time into XX:XX AM/PM format
    fun convertTime(time: String): String {
        val hourNum = time.substring(0, 2)
        val hour = if (hourNum.toInt() % 12 == 0) 12 else hourNum.toInt() % 12
        val minute = time.substring(3, 5)
        val amPm = if (hourNum.toInt() < 12) "AM" else "PM"

        return "$hour:$minute $amPm"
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
        return _events.find { it.id == id }
    }

        // Returns a list of all tags in the event list with no duplicates
    fun getTags(): List<String> {
        return _events
            .flatMap { it.tags }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

        // Returns a list of all hosts in the event list with no duplicates
        fun getHosts(): List<String> {
            return _events
                // For each event in the list, get the host name
                .map { event ->
                    // As long as the host ID is not null, get the host name
                    val hostId = event.host.toIntOrNull()
                    if (hostId != null) {
                        getHostName(hostId)
                    } else {
                        event.host.trim()
                    }
                }
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
        }

        // Gets today's date in "yyyy-MM-dd" format (matches event date format)
    private fun getTodayDateString(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

        // Filters through the event list based on the user's input
    fun filterEvents(
        name: String,
        favorite: Boolean,
        host: String,
        tag: String
    ): List<EventItem> {
        return getUpcomingEvents().filter { event ->
            // If events include the user's input, they will be displayed
            val matchesName = name.isBlank() || event.name.contains(name, ignoreCase = true)

            // Includes events that correlate to the favorite button
            val matchesFavorite = !favorite || event.favorite

            // Gets the host name and compares it to the user's input
            val resolvedHost = event.host.toIntOrNull()?.let { getHostName(it) } ?: event.host.trim()
            val matchesHost = host.isBlank() || host.equals("Host", ignoreCase = true) ||
                    resolvedHost.equals(host, ignoreCase = true)

            // Gets the tag and compares it to the user's input
            val matchesTag = tag.isBlank() || tag == "Select a tag" || event.tags.any {
                it.equals(
                    tag,
                    ignoreCase = true
                )
            }

            matchesName && matchesFavorite && matchesHost && matchesTag
        }
    }
}