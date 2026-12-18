/* Datasource is a Model activity that makes tasks possible like
    - Getting the list of events from the database
    - Validating the user's credentials on log in
    - Getting & saving the user's favorites from/to the database
*/
package com.example.eventful.data

import com.example.eventful.events.EventItem
import com.example.eventful.ui.User
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// Creates a datasource containing the list of events
class Datasource {
    // Fetches the list of events from the database
    suspend fun loadEvents(): List<EventItem> {
        println("!!!!!!!!!! Events fetch")
        // and return the list of events in the console
        val jsonResponse = fetchEventsWithOkHttp()
        println("Response received: $jsonResponse")

        // If the response cannot return events, it will return a fallback list
        if (jsonResponse.isNullOrBlank()) {
            println("!!!! Network fetch returned null or blank response, returning fallback events.")
            return getFallbackEvents()
        }

        // The response is converted into a list of event objects
        val events = parseJsonToEvent(jsonResponse)
        return if (events.isNotEmpty()) events else getFallbackEvents()
    }

    // Parses the JSON string into a list of EventItem objects safely
    fun parseJsonToEvent(jsonString: String): List<EventItem> {
        // Creates the list of events and list from JSON
        val eventList = mutableListOf<EventItem>()
        if (jsonString.isBlank()) return eventList

        try {
            val jsonArray = if (jsonString.trim().startsWith("[")) {
                JSONArray(jsonString)
            } else if (jsonString.trim().startsWith("{")) {
                val rootObj = JSONObject(jsonString)
                rootObj.optJSONArray("events") ?: rootObj.optJSONArray("data") ?: JSONArray()
            } else {
                return eventList
            }

            // With the JSON list, it will get the information from each category in the database
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)

                val id = jsonObject.optInt("id", jsonObject.optString("id", "0").toIntOrNull() ?: (i + 1))
                val nameStr = jsonObject.optString("name", "Event ${i + 1}")
                val imgUrlStr = jsonObject.optString("image_url", "")
                val imgDescStr = jsonObject.optString("image_description", "")
                val hostStr = jsonObject.optString("host_id", "Host")
                val dateStr = jsonObject.optString("event_date", "2000-01-01")
                val timeStr = jsonObject.optString("event_time", "12:00:00")
                val locationStr = jsonObject.optString("location", "")
                val descriptionStr = jsonObject.optString("description", "")
                // TODO: Get list of tags
                val tagsStr = jsonObject.optString("tags", "")

                // Converts all received information into an event object
                val event = EventItem(
                    favorite = false,
                    id = id,
                    imgUrl = imgUrlStr,
                    imgDescription = if (imgDescStr.isNotBlank()) imgDescStr else "Event image",
                    name = nameStr,
                    date = dateStr,
                    time = timeStr,
                    location = locationStr,
                    host = hostStr,
                    description = descriptionStr,
                    tags = tagsStr.split(",")
                )
                // Adds the new event object to the list of events
                eventList.add(event)
            }
        } catch (e: Exception) {
            println("!!!! Error parsing JSON: ${e.message}")
            e.printStackTrace()
        }

        // Returns the list of events
        return eventList
    }

    // Grabs events from the server in JSON form
    private suspend fun fetchEventsWithOkHttp(): String? {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val request = Request.Builder()
                    .url("http://frankie.desales.edu/courses/CS-333/projects26/eventful/getEventsJoined.php")
                    .build()

                println("!!!!! Sending request: $request")

                client.newCall(request).execute().use { response ->
                    println(":):):):)HTTP Code = ${response.code}")
                    if (!response.isSuccessful) {
                        return@withContext null
                    }
                    return@withContext response.body?.string()
                }
            } catch (e: Exception) {
                println("!!!! Network error during OkHttp fetch: ${e.message}")
                e.printStackTrace()
                return@withContext null
            }
        }
    }

    // A fallback event, in case the database cannot be reached
    private fun getFallbackEvents(): List<EventItem> {
        return listOf(
            EventItem(
                favorite = false,
                id = 1,
                imgUrl = "",
                imgDescription = "",
                name = "Fallback Event",
                date = "2026-03-01",
                time = "10:00 AM",
                location = "Main Campus",
                host = "Student Council",
                description = "Sample event description.",
                tags = listOf("")
            )
        )
    }

    // Checks if user is in the database and returns the user object
    suspend fun validateUser(
        username: String,
        password: String
    ): User? {
        return withContext(Dispatchers.IO) {
            println("????? Sending POST request for user: $username")
            try {
                val client = OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(10, TimeUnit.SECONDS)
                    .build()

                // Send parameters as form body (POST)
                val formBody = FormBody.Builder()
                    .add("username", username)
                    .add("password", password)
                    .build()

                val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/validateUser.php"
                val request = Request.Builder()
                    .url(url)
                    .post(formBody)
                    .build()

                println("????? Request URL: $url (POST)")

                client.newCall(request).execute().use { response ->
                    println("????? Response code: ${response.code}")
                    if (!response.isSuccessful) {
                        println("????? Unsuccessful response: ${response.code} - ${response.message}")
                        return@withContext null
                    }
                    val body = response.body?.string() ?: return@withContext null
                    val trimmed = body.trim()
                    println("????? Server response body: $trimmed")

                    // 1. Try parsing as JSON
                    try {
                        val json = JSONObject(trimmed)
                        val id = json.optInt("id", json.optInt("userId", json.optInt("user_id", 1)))
                        val name = json.optString("name", json.optString("host", json.optString("username", username)))

                        if (id != -1 || name.isNotBlank()) {
                            return@withContext User(id = if (id != -1) id else 1, username = name)
                        }
                    } catch (e: Exception) {
                        println("????? Response is not JSON, trying plain text fallback")
                    }

                    // 2. Fallback for plain text / number / boolean responses
                    if (trimmed.isNotBlank() && !trimmed.lowercase().contains("false")) {
                        val id = trimmed.toIntOrNull() ?: 1
                        return@withContext User(id = id, username = username)
                    }

                    println("????? Incorrect credentials or empty response")
                    null
                }
            } catch (e: Exception) {
                println("????? Network error in validateUser: ${e.javaClass.simpleName}: ${e.message}")
                e.printStackTrace()
                null
            }
        }
    }

    // Gets the user favorites by eventID
    suspend fun getUserFavorites(userId: Int): List<Int> {
        return withContext(Dispatchers.IO) {
            val eventIds = mutableListOf<Int>()
            try {
                val client = OkHttpClient()
                val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/getFavorites.php?user_id=$userId"
                val request = Request.Builder()
                    .url(url)
                    .build()

                println("!!!!! Sending getUserFavorites request: $url")

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        return@withContext eventIds
                    }
                    val body = response.body?.string() ?: return@withContext eventIds
                    val trimmed = body.trim()
                    println("!!!!! Server getUserFavorites response: $trimmed")

                    // Parse JSON Array or Object (handles objects, numbers, and strings)
                    try {
                        if (trimmed.startsWith("[")) {
                            val jsonArray = JSONArray(trimmed)
                            for (i in 0 until jsonArray.length()) {
                                val item = jsonArray.opt(i)
                                if (item is JSONObject) {
                                    val id = item.optInt("event_id", item.optInt("id", item.optInt("event_ids", -1)))
                                    if (id != -1) {
                                        eventIds.add(id)
                                    } else {
                                        val strId = item.optString("event_id", item.optString("id", ""))
                                        strId.toIntOrNull()?.let { eventIds.add(it) }
                                    }
                                } else if (item is Number) {
                                    eventIds.add(item.toInt())
                                } else if (item is String) {
                                    item.toIntOrNull()?.let { eventIds.add(it) }
                                }
                            }
                            return@withContext eventIds
                        } else if (trimmed.startsWith("{")) {
                            val jsonObj = JSONObject(trimmed)
                            val jsonArray = jsonObj.optJSONArray("favorites")
                                ?: jsonObj.optJSONArray("event_ids")
                                ?: jsonObj.optJSONArray("ids")
                                ?: JSONArray()
                            for (i in 0 until jsonArray.length()) {
                                val item = jsonArray.opt(i)
                                if (item is JSONObject) {
                                    val id = item.optInt("event_id", item.optInt("id", -1))
                                    if (id != -1) eventIds.add(id)
                                } else if (item is Number) {
                                    eventIds.add(item.toInt())
                                } else if (item is String) {
                                    item.toIntOrNull()?.let { eventIds.add(it) }
                                }
                            }
                            return@withContext eventIds
                        }
                    } catch (e: Exception) {
                        println("Debug: Not JSON, parsing as plain text list")
                    }

                    // Fallback: Parse comma-separated IDs ("1,3,5")
                    if (trimmed.isNotBlank()) {
                        val parts = trimmed.split(",")
                        for (part in parts) {
                            part.trim().toIntOrNull()?.let { eventIds.add(it) }
                        }
                    }
                }
            } catch (e: Exception) {
                println("!!!! Network error during getUserFavorites: ${e.message}")
                e.printStackTrace()
            }
            return@withContext eventIds
        }
    }

    // Saves the user favorites by user_id and event_ids
    suspend fun saveUserFavorites(userId: Int, favorites: List<Int>): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val eventIdsString = favorites.joinToString(",")
                val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/saveFavorites.php?user_id=$userId&event_ids=$eventIdsString"
                val request = Request.Builder()
                    .url(url)
                    .build()

                println("!!!!! Sending saveFavorites request: $url")

                client.newCall(request).execute().use { response ->
                    println("!!!!! Save favorites response code: ${response.code}")
                    return@withContext response.isSuccessful
                }
            } catch (e: Exception) {
                println("!!!! Network error during saveUserFavorites: ${e.message}")
                e.printStackTrace()
                return@withContext false
            }
        }
    }

    // Saves a new event to the database
    suspend fun saveEvent(
        name: String,
        date: String,
        time: String,
        host: String,
        location: String,
        description: String,
        tags: List<String>
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                // Converts the provided information to a string to insert into the database
                val client = OkHttpClient()
                val tagsString = tags.joinToString(",")
                val formBody = FormBody.Builder()
                    .add("name", name)
                    .add("event_date", date)
                    .add("event_time", time)
                    .add("host", host)
                    .add("location", location)
                    .add("description", description)
                    .add("tags", tagsString)
                    .build()

                // Connects to the database
                val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/saveEvent.php"
                val request = Request.Builder()
                    .url(url)
                    .post(formBody)
                    .build()

                println("!!!!! Sending saveEvent request to $url with name=$name")

                // Saving the newly created event string to the database
                client.newCall(request).execute().use { response ->
                    println("!!!!! Save event response code: ${response.code}")
                    val body = response.body?.string() ?: ""
                    println("!!!!! Save event response body: $body")
                    return@withContext response.isSuccessful
                }
            } catch (e: Exception) {
                println("!!!! Network error during saveEvent: ${e.message}")
                e.printStackTrace()
                return@withContext false
            }
        }
    }
}
