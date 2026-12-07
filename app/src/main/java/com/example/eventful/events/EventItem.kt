package com.example.eventful.events

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import java.io.Serializable

// Creates a data class for the event object
data class EventItem(
    // Favorite: Boolean variable to determine if the event is favorited or not
    var favorite: Boolean = false,

    // ID: Integer to easily identify the event
    val id: Int,

    // The images will simply use a placeholder
    // until I better understand how to upload images to the database
    @DrawableRes var imageResourceId: Int,
    @StringRes var imgDescription: Int,

    // The rest of the variables describe the event information and are named accordingly
        // Basic information
    val name: String,
    val date: String,
    val time: String,
    val location: String,
        // Detailed information
    val host: String,
    val description: String,
    @StringRes val tags: List<Int>

)