package com.example.eventful.events

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import java.io.Serializable

// Creates a data class for the event object
data class EventItem(
    // Favorite: Boolean variable to determine if the event is favorited or not
    var favorite: Boolean = false,

    // The rest of the variables are all Ints as they are all resources

    // Drawable and String resources for the image and its description
    @DrawableRes var imageResourceId: Int,
    @StringRes var imgDescription: Int,

    // String resources for the event's basic information seen in the event list and detail activities
    @StringRes var name: Int,
    @StringRes var date: Int,
    @StringRes var time: Int,
    @StringRes var location: Int,

    // String resources for the information described in the event detail activity
    @StringRes var host: Int,
    @StringRes var description: Int,
    @StringRes var tags: List<Int>

) : Serializable // In order to pass the event object between activities, it must be serializable