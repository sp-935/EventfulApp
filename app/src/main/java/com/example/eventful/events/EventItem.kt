/* EventItem is a data class that helps format the event information
 */
package com.example.eventful.events

// Creates a data class for the event object
data class EventItem(
    // Favorite: Boolean variable to determine if the event is favorited or not
    var favorite: Boolean = false,

    // ID: Integer to easily identify the event
    val id: Int,

    // The images will simply use a placeholder
    var imgUrl: String = "",
    var imgDescription: String = "",

    // The rest of the variables describe the event information and are named accordingly
        // Basic information
    val name: String,
    val date: String,
    val time: String,
    val location: String,
        // Detailed information
    val host: String,
    val description: String,
        // The tags specifically use a list of strings
    val tags: List<String>
)