package com.example.eventful.data

import com.example.eventful.R
import com.example.eventful.events.EventItem

// Creates a datasource containing the list of events
class Datasource {
    // This function loads each of the events in the list
    fun loadEvents(): List<EventItem> {
        // Since this is a simple prototype, I am simply creating the same event 5 times.
        return List(5) {
            EventItem(
                favorite = false,
                R.drawable.background_placeholder,
                imgDescription = R.string.imgDesc_ph,
                name = R.string.name_ph,
                date = R.string.date_ph,
                time = R.string.time_ph,
                location = R.string.location_ph,
                host = R.string.host_ph,
                description = R.string.description_ph,
                tags = listOf(
                    // There are many tags included to test the scrollability of the lazy row in the event detail activity
                    R.string.tag1,
                    R.string.tag2,
                    R.string.tag3,
                    R.string.tag4,
                    R.string.tag5,
                    R.string.tag6,
                    R.string.tag7,
                    R.string.tag8,
                    R.string.tag9,
                    R.string.tag10
                )
            )
        }
    }
}