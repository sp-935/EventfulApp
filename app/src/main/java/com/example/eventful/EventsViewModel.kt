package com.example.eventful

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.eventful.events.EventItem
import com.example.eventful.data.Datasource

// Creates a view model for the events that extends from the viewModel class
class EventsViewModel : ViewModel() {
    // Gathers the list of events from the datasource
    private val _events = mutableStateListOf<EventItem>().apply {
        addAll(Datasource().loadEvents())
    }

    // Allows for an individual event to be accessed
    val events: List<EventItem> get() = _events

    // Allows for the favorited status of an event to be toggled
    fun toggleFavorite(event: EventItem) {
        val index = _events.indexOf(event)
        if (index != -1) {
            val updatedEvent = event.copy(favorite = !event.favorite)
            _events[index] = updatedEvent
        }
    }
}