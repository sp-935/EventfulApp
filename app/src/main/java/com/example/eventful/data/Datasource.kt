package com.example.eventful.data

import com.example.eventful.events.EventItem
import okhttp3.OkHttpClient
import okhttp3.Request
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

// Creates a datasource containing the list of events
class Datasource {
    // It will fetch the list of events from the database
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

    // This function parses the JSON string into a list of EventItem objects safely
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

    // This function grabs the events from the server to grab the JSON of events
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

    // This function serves as a fallback in case the database cannot be reached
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

    // Function to check if user is in the database and return their user ID
    suspend fun validateUser(
        username: String,
        password: String
    ): Int? {
        return withContext(Dispatchers.IO) {
            try {
                // Goes to the PHP URL to validate the user
                val client = OkHttpClient()
                val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/validateUser.php?username=$username&password=$password"
                val request = Request.Builder()
                    .url(url)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext null
                    val body = response.body?.string() ?: return@withContext null

                    // Print the server response in Logcat to see its format
                    println("?????Server response: $body")

                    val trimmed = body.trim()

                    // Option A: If response is JSON (e.g. {"id": 1, ...})
                    try {
                        val json = JSONObject(trimmed)
                        val id = json.optInt("id", json.optInt("userId", -1))
                        if (id != -1) return@withContext id
                    } catch (e: Exception) {
                        // Not JSON, proceed to plain text check
                    }

                    // Option B: If response contains success / true, parse ID or return default
                    if (trimmed.lowercase().contains("true") || trimmed.contains("success", ignoreCase = true)) {
                        // If your PHP script returns something like "true,1", split by comma:
                        val parts = trimmed.split(",")
                        if (parts.size > 1) {
                            return@withContext parts[1].trim().toIntOrNull()
                        }
                        // If it just returns success, you might need to fetch the ID or return 1 as a placeholder
                        return@withContext 1
                    }

                    null
                }
            } catch (e: Exception) {
                println("?????Network error during validateUser: ${e.message}")
                e.printStackTrace()
                null
            }
        }
    }
}