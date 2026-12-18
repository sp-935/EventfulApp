/* MainActivity is a Model activity that makes tasks possible like
    - Saving log-in information between sessions
    - Saving favorited events between sessions
    - Indicating which screen is opened first on startup
*/
package com.example.eventful

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.eventful.ui.User
import com.example.eventful.ui.theme.EventfulTheme
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request

// The MainActivity class marks the start of the app
class MainActivity : ComponentActivity() {
    // First, the ViewModel is initialized here to restore the user's information
    // both during onCreate and onDestroy
    private val viewModel: EventsViewModel by viewModels()

    // The onCreate function is modified to restore the user's information before the app is opened
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Restores the logged-in user from SharedPreferences on app startup
        val sharedPreferences = getSharedPreferences("EventfulPrefs", Context.MODE_PRIVATE)
        val savedUserId = sharedPreferences.getInt("logged_in_user_id", 0)
        val savedUsername = sharedPreferences.getString("logged_in_username", null)

        // If there is a saved user from SharedPreferences,
        // assigns it to the user class in the viewModel
        if (savedUserId != 0 && (viewModel.currentUser == null || viewModel.currentUser?.id == 0)) {
            // Restore the user object in the ViewModel with the actual saved username
            viewModel.currentUser = User(
                id = savedUserId,
                username = savedUsername ?: "User_$savedUserId"
            )
        }

        // The lifecycleScope allows the program to run tasks in the background
        lifecycleScope.launch {
            // Gets the user from viewModel
            val user = viewModel.currentUser
            if (user != null && user.id != 0) {
                // Gets the user's favorites (if user is valid)
                viewModel.loadUserFavorites(user.id)
            }
        }

        // When the app actually opens...
        setContent {
            EventfulTheme {
                // Gets the user from viewModel
                val user = viewModel.currentUser

                // If the user is valid, indicates which screen to open
                val isLoggedIn = (user != null && user.id != 0)
                App(
                    loggedIn = isLoggedIn,
                    viewModel = viewModel
                )
            }
        }
    }

    // When the user closes the app, onDestroy updates any changed favorites to the database
    override fun onDestroy() {
        super.onDestroy()

        // Indicates in the background which user was logged in
        val user = viewModel.currentUser
        if (user != null && user.id != 0) {
            // If the user is valid, stores the user's favorites
            val favorites = viewModel.userFavorites

            // While the app is closed...
            Thread {
                try {
                    // Connects to the database
                    val client = OkHttpClient()
                    val eventIdsString = favorites.joinToString(",")
                    val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/saveFavorites.php?user_id=${user.id}&event_ids=$eventIdsString"
                    val request = Request.Builder()
                        .url(url)
                        .build()

                    // If successful, updates the user's favorites
                    client.newCall(request).execute().use { response ->
                        if (response.isSuccessful) {
                            println("Successfully updated user favorites on onDestroy")
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }
}