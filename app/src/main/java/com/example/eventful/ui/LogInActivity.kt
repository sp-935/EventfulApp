/* LogInScreen is a View activity that makes tasks possible like
    - Checking a user's inputs and verifying them with the database
*/
package com.example.eventful.ui

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.eventful.EventsViewModel
import com.example.eventful.R
import com.example.eventful.data.Datasource
import kotlinx.coroutines.launch

// This function creates the login screen
// Which will need navController for navigation
// And viewModel for data transfer
@Composable
fun LogInScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: EventsViewModel = viewModel()
) {
    // Variables/databases to help with logging in
    val coroutineScope = rememberCoroutineScope()
    val datasource = remember { Datasource() }
    val context = LocalContext.current

    // Variables to remember inputted username/password
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Variables to store the different login messages
    val defaultMessage = stringResource(R.string.login_intro)
    val errorUsernameEmpty = stringResource(R.string.login_error1, stringResource(R.string.username))
    val errorPasswordEmpty = stringResource(R.string.login_error1, stringResource(R.string.password))
    val errorIncorrect = stringResource(R.string.login_error2)

    // Variables to store the message and its color
    var message by remember { mutableStateOf(defaultMessage) }
    var messageColor by remember { mutableStateOf(Color.Black) }

    // Creates a basic column of text fields and a button
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
    ) {
        // Welcome message text
        Text(
            text = stringResource(R.string.login_welcome),
            fontSize = 24.sp,
            color = Color.Black
        )
        // App name text
        Text(
            text = stringResource(R.string.app_name),
            fontSize = 72.sp,
            color = Color(0xFF51D3ED),
            fontWeight = FontWeight.Bold
        )

        // Spacer to add space
        Spacer(modifier = Modifier.height(64.dp))

        // Text space to prompt signing in
        // But will change if there is an error
        Text(
            text = message,
            color = messageColor,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(8.dp)
        )

        // Text fields for username and password
        LoginTextField(
            input = username,
            onChange = { username = it },
            label = R.string.username
        )
        LoginTextField(
            input = password,
            onChange = { password = it },
            label = R.string.password,
            hideField = true,
            action = ImeAction.Go,
            type = KeyboardType.Password
        )

        // Spacer to add more space
        Spacer(modifier = Modifier.height(16.dp))

        // Button to log in
        Button(
            onClick = {
                if (username.isBlank()) {
                    // If the username is blank, displays an error
                    message = errorUsernameEmpty
                    messageColor = Color.Red
                } else if (password.isBlank()) {
                    // If the password is blank, displays an error
                    message = errorPasswordEmpty
                    messageColor = Color.Red
                } else {
                    // Uses ViewModel to log in
                    viewModel.login(
                        context = context,
                        username = username,
                        password = password,
                        onSuccess = {
                            // If successful, navigates to the event list
                            navController.navigate("event-list")
                        },
                        onError = {
                            // If unsuccessful, displays an error
                            message = errorIncorrect
                            messageColor = Color.Red
                        }
                    )
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF51D3ED),
                contentColor = Color.White
            ),
            modifier = Modifier
                .width(200.dp)
                .height(50.dp)
        ) {
            Text(text = stringResource(R.string.login_button))
        }
    }
}

// A composable for the text fields that makes it easier to create them
// Takes in parameters for desired input, onChange (lambda), and label (string resource)
// Also accepts additional parameters for formatting and hiding the field
@Composable
fun LoginTextField(
    input: String,
    onChange: (String) -> Unit,
    label: Int,
    type: KeyboardType = KeyboardType.Text,
    action: ImeAction = ImeAction.Next,
    hideField: Boolean = false
) {
    // Creates a standard text field
    TextField(
        // Sets the parameters to their values (input, onChange, label)
        value = input,
        onValueChange = onChange,
        label = { Text(stringResource(label)) },
        // Makes the field single line
        singleLine = true,
        // Sets the keyboard type and action
        keyboardOptions = KeyboardOptions(
            keyboardType = type,imeAction = action),
        // Hides the field if hideField is true
        visualTransformation = if (hideField) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        // Sets the colors of the field
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color(0xFF51D3ED),
            unfocusedIndicatorColor = Color.Gray
        ),
        modifier = Modifier.padding(8.dp)
    )
}

