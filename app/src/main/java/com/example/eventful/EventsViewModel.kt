package com.example.eventful

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.eventful.data.Datasource
import com.example.eventful.events.EventItem
import kotlinx.coroutines.launch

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

    // This function looks up events by ID and returns the eventItem
    fun getEventByID(id: Int): EventItem? {
        return _events.find { it.id == id }
    }
}