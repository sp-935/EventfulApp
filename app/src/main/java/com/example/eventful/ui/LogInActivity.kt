package com.example.eventful.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.eventful.R
import com.example.eventful.data.Datasource
import kotlinx.coroutines.launch

// This function creates the login screen
@Composable
fun LogInScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController
) {
    // Variables to help with logging in
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val datasource = remember { Datasource() }

    // Variables to remember inputted username/password
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Variables to store the login message (initialized to welcome message)
    var message by remember { mutableStateOf(context.getString(R.string.login_welcome)) }
    var messageColor by remember { mutableStateOf(Color.Black) }

    // I, unfortunately, do not remember the passwords in the database
    // This may be removed last-minute or in future updates
    // But this is just to make sure I can get into the app properly
    var backupCounter by remember { mutableStateOf(0) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxSize()
    ){
        Text(
            text = stringResource(R.string.login_welcome),
            fontSize = 24.sp,
            color = Color.Black
        )
        Button(
            onClick = {
                backupCounter++
                if (backupCounter == 5) {
                    navController.navigate("event-list/5")
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            )
        ){
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 72.sp,
                color = Color(0xFF51D3ED),
                fontWeight = FontWeight.Bold
            )
        }


        Spacer(modifier = Modifier.height(64.dp))

        Text(
            text = message,
            color = messageColor,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(8.dp)
        )
        TextField(
            value = username,
            onValueChange = { username = it },
            label = { Text(stringResource(R.string.username)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color(0xFF51D3ED),
                unfocusedIndicatorColor = Color.Gray
            ),
            modifier = Modifier.padding(8.dp)
        )
        TextField(
            value = password,
            onValueChange = { password = it },
            label = { Text(stringResource(R.string.password)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Go
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color(0xFF51D3ED),
                unfocusedIndicatorColor = Color.Gray
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                if (username.isBlank()) {
                    message = context.getString(R.string.login_error1, context.getString(R.string.username))
                } else if (password.isBlank()) {
                    message = context.getString(R.string.login_error1, context.getString(R.string.password))
                } else {
                    coroutineScope.launch {
                        val result = datasource.validateUser(username, password)
                        if (result != null) {
                            navController.navigate("event-list/$result")
                        } else {
                            message = context.getString(R.string.login_error2)
                        }
                    }
                }
                messageColor = Color.Red
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF51D3ED),
                contentColor = Color.White
            )
        ) {
            Text(text = stringResource(R.string.login_button))
        }
    }
}