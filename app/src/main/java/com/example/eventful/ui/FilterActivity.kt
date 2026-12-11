package com.example.eventful.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.eventful.EventsViewModel
import com.example.eventful.R

// This function allows the user to filter events based on the selected options
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterOptionScreen(
    navController: NavController,
    viewModel: EventsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    // Variables for event name, host, and tags
    var eventSearch by remember { mutableStateOf("") }
    var favoriteSearch by remember { mutableStateOf(false) }
    var hostSearch by remember { mutableStateOf("") }
    var tagSearch by remember { mutableStateOf("") }

    // Variables for host dropdown
    var hostExpanded by remember { mutableStateOf(false) }
    val availableHosts = viewModel.getHosts()
    val filteredHosts = remember(hostSearch, availableHosts) {
        if (hostSearch.isBlank()) availableHosts
        else availableHosts.filter { it.contains(hostSearch, ignoreCase = true) }
    }

    // Variables for tags dropdown
    var expanded by remember { mutableStateOf(false) }
    val availableTags = viewModel.getTags()
    val defaultTagText = stringResource(R.string.filter_tag_text)

    // Creates a top bar to overlay options and allow for easy search
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // Title text: Filter Options
                    Text(
                        text = stringResource(R.string.filter_options),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                // Navigation icon to go back to previous screen
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text(
                            text = "<",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    // Search button that will take user's input and display filtered events
                    IconButton(
                        onClick = {
                            // TODO: On click, navigates to filtered screen
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.search),
                            contentDescription = stringResource(R.string.search),
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.DarkGray,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            // Text-based search for title
            item {
                TextField(
                    value = eventSearch,
                    onValueChange = { input ->
                        eventSearch = input
                    },
                    label = {
                        Text(
                            text = stringResource(R.string.filter_event)
                        )
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Blue,
                        unfocusedIndicatorColor = Color.Gray
                    ),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                        .fillMaxWidth()
                )
            }

            // Switch to filter by favorites
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.filter_favorite),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Switch(
                        checked = favoriteSearch,
                        onCheckedChange = { input ->
                            favoriteSearch = input
                        },
                        colors = SwitchDefaults.colors(
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.White,
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Color.Blue
                        )
                    )
                }
            }

            // TODO: Text-based (Dropdown) search for host
            item{
                Box(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                ) {
                    ExposedDropdownMenuBox(
                        expanded = hostExpanded && filteredHosts.isNotEmpty(),
                        onExpandedChange = { hostExpanded = !hostExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = hostSearch,
                            onValueChange = { input ->
                                hostSearch = input
                                hostExpanded = true
                            },
                            label = { Text(text = "Host") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = hostExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                focusedBorderColor = Color.Blue,
                                unfocusedBorderColor = Color.Gray
                            ),
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = hostExpanded && filteredHosts.isNotEmpty(),
                            onDismissRequest = { hostExpanded = false }
                        ) {
                            filteredHosts.forEach { host ->
                                DropdownMenuItem(
                                    text = { Text(text = host) },
                                    onClick = {
                                        hostSearch = host
                                        hostExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Dropdown for tags
            item {
                Box(
                    modifier = Modifier
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                ) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = if (tagSearch.isEmpty()) (defaultTagText) else tagSearch,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(text = stringResource(R.string.tags)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                                focusedBorderColor = Color.Blue,
                                unfocusedBorderColor = Color.Gray
                            ),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            availableTags.forEach { tag ->
                                DropdownMenuItem(
                                    text = { Text(text = tag) },
                                    onClick = {
                                        tagSearch = if (tag == defaultTagText) "" else tag
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun FilteredScreen(

) {

}