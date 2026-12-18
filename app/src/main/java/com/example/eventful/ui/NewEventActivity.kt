/* NewEventActivity is a View activity that makes tasks possible like
    - Creating a new event
 */
package com.example.eventful.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.eventful.EventsViewModel
import com.example.eventful.R
import java.util.Calendar
import java.util.Locale

// This screen allows the user to create a new event
// It requires a navController for navigation and a viewModel to add the event & other info
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewEventScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: EventsViewModel
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    // The main text will display the new event tab
                    Text(
                        text = stringResource(R.string.new_event),
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                navigationIcon = {
                    // The back button will take the user back to the previous screen
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text(
                            text = "<",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF51D3ED),
                    titleContentColor = Color.White
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        // Variables to remember basic inputs
        var name by rememberSaveable { mutableStateOf("") }
        var date by rememberSaveable { mutableStateOf("") }
        var time by rememberSaveable { mutableStateOf("") }
        val host: String = viewModel.currentUser!!.username
        var location by rememberSaveable { mutableStateOf("") }
        var description by rememberSaveable { mutableStateOf("") }
        var tags by rememberSaveable { mutableStateOf(setOf<String>()) }

        // Variables for more advanced inputs (calendar & time picker)
        val context = LocalContext.current
        val calendar = Calendar.getInstance()

        // Date Picker
        val datePickerDialog = android.app.DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                date = String.format(
                    Locale.getDefault(),
                    "%04d-%02d-%02d",
                    year,
                    month + 1,
                    dayOfMonth
                )
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Time Picker
        val timePickerDialog = android.app.TimePickerDialog(
            context,
            { _, hourOfDay, minute ->
                time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute)
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false // set true for 24-hour view
        )

        // Tags dropdown, allows multi-select state for tags
        var expanded by remember { mutableStateOf(false) }
        val tagsString = tags.joinToString(", ")

        // Get existing tags from ViewModel
        val availableTags = viewModel.getTags()

        // "Are you sure?" Button counter & Button Change
        var showConfirmationDialog by remember { mutableStateOf(false) }
        var button by remember { mutableStateOf(R.string.add_event) }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item {
                // Text fields
                EventInput(
                    label = stringResource(R.string.event_name),
                    input = name,
                    onChange = { name = it }
                )
                EventInput(
                    label = stringResource(R.string.event_date),
                    input = date,
                    readOnly = true,
                    onClick = { datePickerDialog.show() } // or
                )
                EventInput(
                    label = stringResource(R.string.event_time),
                    input = time,
                    readOnly = true,
                    onClick = { timePickerDialog.show() } // or
                )
                EventInput(
                    label = stringResource(R.string.event_host),
                    input = host,
                    readOnly = true
                )
                EventInput(
                    label = stringResource(R.string.event_location),
                    input = location,
                    onChange = { location = it }
                )
                EventInput(
                    label = stringResource(R.string.event_description),
                    input = description,
                    onChange = { description = it },
                    isSingle = false
                )
                // Dropdown for tags (Multi-select)
                Box(
                    modifier = Modifier.padding(8.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Since this field works differently than usual, I didn't use EventInput
                        TextField(
                            value = tagsString,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(text = stringResource(R.string.event_tags)) },
                            placeholder = { Text(text = stringResource(R.string.tags_ph)) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color(0xFF51D3ED),
                                unfocusedIndicatorColor = Color.Gray
                            ),
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            // Add a dropdown item for each available tag
                            availableTags.forEach { tag ->
                                val isSelected = tag in tags
                                DropdownMenuItem(
                                    text = { Text(text = tag) },
                                    leadingIcon = {
                                        Checkbox(
                                            checked = isSelected,
                                            // This is handled by item onClick
                                            onCheckedChange = null,
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = Color(0xFF51D3ED),
                                                uncheckedColor = Color.Gray
                                            )
                                        )
                                    },
                                    onClick = {
                                        // Toggle selection without closing the menu automatically
                                        tags = if (isSelected) {
                                            tags - tag
                                        } else {
                                            tags + tag
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Spacer
                Spacer(modifier = Modifier.height(16.dp))

                // Add Event Button
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            if (showConfirmationDialog) {
                                // On second click, add the event using input
                                viewModel.addEvent(
                                    name,
                                    date,
                                    time,
                                    host,
                                    location,
                                    description,
                                    tags
                                )
                                // Navigate back to Event List
                                navController.popBackStack()
                            } else {
                                // On first click, show confirmation dialog
                                showConfirmationDialog = true
                                button = R.string.confirm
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
                        Text(text = stringResource(button))
                    }
                }
            }
        }
    }
}

// A composable function to easily create text fields
// Takes in inputs for state, label, and other keyboard options
@Composable
fun EventInput(
    label: String,
    input: String = "",
    onChange: (String) -> Unit = {},
    options: KeyboardOptions = KeyboardOptions.Default.copy(
        imeAction = ImeAction.Next
    ),
    isSingle: Boolean = true,
    readOnly: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier.padding(8.dp)
    ) {
        TextField(
            value = input,
            onValueChange = { onChange(it) },
            label = { Text(text = label) },
            keyboardOptions = options,
            singleLine = isSingle,
            readOnly = readOnly,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color(0xFF51D3ED),
                unfocusedIndicatorColor = Color.Gray
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Overlay transparent clickable box when readOnly + onClick is provided
        if (readOnly && onClick != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { onClick() }
            )
        }
    }
}