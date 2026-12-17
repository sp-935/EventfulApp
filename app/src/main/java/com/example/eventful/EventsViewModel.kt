package com.example.eventful

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventful.data.Datasource
import com.example.eventful.events.EventItem
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventsViewModel : ViewModel() {
    // This variable contains the mutable list of events
    private val _events = mutableStateListOf<EventItem>()

    // This variable establishes the list, making it uneditable for the user
    val events: List<EventItem>
        get() = _events

    // This function will load the events from the datasource
    init {
        viewModelScope.launch {

            try {

                println("!!!! About to load events")

                val loadedEvents = Datasource().loadEvents()

                _events.clear()
                _events.addAll(loadedEvents)

                println("!!!! Loaded ${loadedEvents.size} events")

            } catch (e: Exception) {

                println("!!!! ERROR LOADING EVENTS")
                e.printStackTrace()

            }
        }
    }

    // Automatically filters for upcoming events (today and future) sorted by today's date
    fun getUpcomingEvents(): List<EventItem> {
        val today = getTodayDateString()
        return _events.filter { it.date >= today }.sortedBy { it.date }
    }

    // Automatically filters for past events sorted newest to oldest
    fun getPastEvents(): List<EventItem> {
        val today = getTodayDateString()
        return _events.filter { it.date < today }.sortedByDescending { it.date }
    }

    // Automatically filters for events happening today
    fun getTodayEvents(): List<EventItem> {
        val today = getTodayDateString()
        return _events.filter { it.date == today }
    }

    // This function allows the user to toggle event as a favorite
    fun toggleFavorite(event: EventItem) {
        val index = _events.indexOf(event)

        if (index != -1) {
            val updatedEvent = event.copy(
                favorite = !event.favorite
            )

            _events[index] = updatedEvent
        }
    }

    // FORMAT FUNCTIONS

    // This simple function converts the date string into a Month DD, YYYY format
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

    // This simple function converts the time into XX:XX AM/PM format
    fun convertTime(time: String): String {
        val hourNum = time.substring(0, 2)
        val hour = if (hourNum.toInt() % 12 == 0) 12 else hourNum.toInt() % 12
        val minute = time.substring(3, 5)
        val amPm = if (hourNum.toInt() < 12) "AM" else "PM"

        return "$hour:$minute $amPm"
    }

    // FILTER FUNCTIONS

    // This function looks up events by ID and returns the eventItem
    fun getEventByID(id: Int): EventItem? {
        return _events.find { it.id == id }
    }

    // This function returns a list of all tags with no duplicates
    fun getTags(): List<String> {
        return _events
            .flatMap { it.tags }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    fun getHosts(): List<String> {
        return _events
            .map { it.host.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    // Get today's date in "yyyy-MM-dd" format (matches event date format)
    private fun getTodayDateString(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return dateFormat.format(Date())
    }

    // This function filters through the event list based on the user's input
    fun filterEvents(
        name: String,
        favorite: Boolean,
        host: String,
        tag: String
    ): List<EventItem> {
        return _events.filter { event ->
            val matchesName = name.isBlank() || event.name.contains(name, ignoreCase = true)
            val matchesFavorite = !favorite || event.favorite
            val matchesHost = host.isBlank() || host.equals("Host", ignoreCase = true) || event.host.equals(host, ignoreCase = true)
            val matchesTag = tag.isBlank() || tag == "Select a tag" || event.tags.any { it.equals(tag, ignoreCase = true) }

            matchesName && matchesFavorite && matchesHost && matchesTag
        }
    }
}