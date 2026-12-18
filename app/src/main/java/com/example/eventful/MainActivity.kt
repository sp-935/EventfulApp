package com.example.eventful

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.example.eventful.data.Datasource
import com.example.eventful.ui.User
import com.example.eventful.ui.theme.EventfulTheme
import kotlinx.coroutines.launch
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request

class MainActivity : ComponentActivity() {

    private val viewModel: EventsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Restore logged-in user from SharedPreferences on app startup
        val sharedPreferences = getSharedPreferences("EventfulPrefs", Context.MODE_PRIVATE)
        val savedUserId = sharedPreferences.getInt("logged_in_user_id", 0)
        val savedUsername = sharedPreferences.getString("logged_in_username", null)

        // If there is a saved user ID and the current user is not set, restore it
        if (savedUserId != 0 && (viewModel.currentUser == null || viewModel.currentUser?.id == 0)) {
            // Restore the user object in the ViewModel with the actual saved username
            viewModel.currentUser = User(
                id = savedUserId,
                username = savedUsername ?: "User_$savedUserId"
            )
        }

        // Runs suspend functions inside lifecycleScope.launch
        lifecycleScope.launch {
            // Gets the user from viewModel
            val user = viewModel.currentUser
            if (user != null && user.id != 0) {
                // Gets the user's favorites
                viewModel.loadUserFavorites(user.id)
            }
        }

        setContent {
            EventfulTheme {
                // If the user is logged in, navigate to the event list screen instead of the login screen
                val user = viewModel.currentUser
                val isLoggedIn = (user != null && user.id != 0)
                App(
                    loggedIn = isLoggedIn,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()

        val user = viewModel.currentUser
        if (user != null && user.id != 0) {
            val favorites = viewModel.userFavorites
            Thread {
                try {
                    val client = OkHttpClient()
                    val eventIdsString = favorites.joinToString(",")
                    val url = "http://frankie.desales.edu/courses/CS-333/projects26/eventful/saveFavorites.php?user_id=${user.id}&event_ids=$eventIdsString"
                    val request = Request.Builder()
                        .url(url)
                        .build()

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