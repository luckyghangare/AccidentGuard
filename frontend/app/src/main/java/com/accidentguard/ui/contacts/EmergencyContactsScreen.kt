package com.accidentguard.ui.contacts

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.accidentguard.data.model.EmergencyContact
import com.accidentguard.ui.components.*
import com.accidentguard.ui.navigation.Screen
import com.accidentguard.ui.theme.*
import com.accidentguard.viewmodel.ContactViewModel

@Composable
fun EmergencyContactsScreen(
    navController: NavController,
    viewModel: ContactViewModel
) {
    val colors = LocalUserColors.current
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newPhone by remember { mutableStateOf("") }
    var newRel by remember { mutableStateOf("Family") }
    var newIsPrimary by remember { mutableStateOf(false) }
    var addValidationError by remember { mutableStateOf<String?>(null) }

    var showEditDialog by remember { mutableStateOf(false) }
    var editContact by remember { mutableStateOf<EmergencyContact?>(null) }
    var editName by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editRel by remember { mutableStateOf("") }
    var editIsPrimary by remember { mutableStateOf(false) }
    var editValidationError by remember { mutableStateOf<String?>(null) }

    var contactToDelete by remember { mutableStateOf<EmergencyContact?>(null) }

    val primaryContacts = remember(state.contacts) { state.contacts.filter { it.isPrimary } }
    val secondaryContacts = remember(state.contacts) { state.contacts.filter { !it.isPrimary } }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    fun isValidPhone(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        return digits.length in 7..15
    }

    Scaffold(
        topBar = {
            UserTopBar(
                title = "Emergency Contacts",
                subtitle = "${state.contacts.size} trusted contacts",
                onBackClick = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Dashboard.route)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            addValidationError = null
                            showAddDialog = true
                        }
                    ) {
                        Icon(Icons.Rounded.PersonAdd, contentDescription = "Add Contact", tint = Color.White)
                    }
                }
            )
        },
        bottomBar = { UserBottomNavigation(navController = navController) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    addValidationError = null
                    showAddDialog = true
                },
                containerColor = UserElectricBlue,
                contentColor = Color.White
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Emergency Contact")
            }
        },
        containerColor = colors.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 76.dp)
        ) {
            if (state.receivedInvitations.isNotEmpty()) {
                item {
                    Text(
                        text = "Pending Invitations (${state.receivedInvitations.size})",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.receivedInvitations, key = { "inv-${it.id}" }) { invitation ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.cardSurface),
                        border = BorderStroke(1.dp, UserElectricBlue.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = invitation.name,
                                    color = colors.textPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = invitation.phoneNumber,
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.acceptInvitation(invitation.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = UserSafeGreen),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Accept", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.rejectInvitation(invitation.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Decline", color = UserDangerRed, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            if (state.contacts.isEmpty() && state.receivedInvitations.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 56.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(colors.iconSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContactPhone,
                                contentDescription = null,
                                tint = UserElectricBlue,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Emergency Contacts",
                            color = colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add family members or friends who should receive instant alerts and GPS location if a crash occurs.",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                addValidationError = null
                                showAddDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Emergency Contact", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (primaryContacts.isNotEmpty()) {
                item {
                    Text(
                        text = "Primary Emergency Contact",
                        color = UserTeal,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(primaryContacts, key = { "pri-${it.id}" }) { contact ->
                    EmergencyContactCard(
                        contact = contact,
                        onCall = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}")))
                        },
                        onEdit = {
                            editContact = contact
                            editName = contact.name
                            editPhone = contact.phoneNumber
                            editRel = contact.relationshipType
                            editIsPrimary = contact.isPrimary
                            editValidationError = null
                            showEditDialog = true
                        },
                        onDelete = { contactToDelete = contact }
                    )
                }
            }

            if (secondaryContacts.isNotEmpty()) {
                item {
                    Text(
                        text = "All Trusted Contacts",
                        color = colors.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(secondaryContacts, key = { "sec-${it.id}" }) { contact ->
                    EmergencyContactCard(
                        contact = contact,
                        onCall = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}")))
                        },
                        onEdit = {
                            editContact = contact
                            editName = contact.name
                            editPhone = contact.phoneNumber
                            editRel = contact.relationshipType
                            editIsPrimary = contact.isPrimary
                            editValidationError = null
                            showEditDialog = true
                        },
                        onDelete = { contactToDelete = contact }
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.cardElevated),
                    border = BorderStroke(1.dp, colors.cardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.tealSoftBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = UserTeal
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Automatic Emergency Broadcast",
                                color = colors.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Verified contacts receive crash notifications and live GPS location when SOS is confirmed.",
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Add Emergency Contact", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it; addValidationError = null },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPhone,
                        onValueChange = { newPhone = it; addValidationError = null },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newRel,
                        onValueChange = { newRel = it },
                        label = { Text("Relationship (Father, Spouse, Friend)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Primary Emergency Contact", color = colors.textPrimary, fontSize = 13.sp)
                        Switch(checked = newIsPrimary, onCheckedChange = { newIsPrimary = it })
                    }
                    addValidationError?.let {
                        Text(it, color = UserDangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            newName.trim().length < 2 -> addValidationError = "Enter a valid contact name."
                            !isValidPhone(newPhone) -> addValidationError = "Enter a valid phone number (7–15 digits)."
                            else -> {
                                viewModel.addContact(newName.trim(), newPhone.trim(), newRel.trim().ifBlank { "Family" }, newIsPrimary)
                                showAddDialog = false
                                newName = ""
                                newPhone = ""
                                newRel = "Family"
                                newIsPrimary = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                ) { Text("Add Contact", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    // Edit Dialog
    if (showEditDialog && editContact != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = colors.cardSurface,
            title = { Text("Edit Contact", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it; editValidationError = null },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editPhone,
                        onValueChange = { editPhone = it; editValidationError = null },
                        label = { Text("Phone Number") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editRel,
                        onValueChange = { editRel = it },
                        label = { Text("Relationship") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Primary Emergency Contact", color = colors.textPrimary, fontSize = 13.sp)
                        Switch(checked = editIsPrimary, onCheckedChange = { editIsPrimary = it })
                    }
                    editValidationError?.let {
                        Text(it, color = UserDangerRed, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when {
                            editName.trim().length < 2 -> editValidationError = "Enter a valid contact name."
                            !isValidPhone(editPhone) -> editValidationError = "Enter a valid phone number."
                            else -> {
                                viewModel.updateContact(
                                    editContact!!.id,
                                    editName.trim(),
                                    editPhone.trim(),
                                    editRel.trim().ifBlank { "Family" },
                                    editIsPrimary
                                )
                                showEditDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserElectricBlue)
                ) { Text("Save", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    // Delete Confirmation Dialog
    contactToDelete?.let { contact ->
        AlertDialog(
            onDismissRequest = { contactToDelete = null },
            containerColor = colors.cardSurface,
            title = { Text("Remove Contact?", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Remove ${contact.name} (${contact.phoneNumber}) from your emergency broadcast list?",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteContact(contact.id)
                        contactToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UserDangerRed)
                ) { Text("Remove", color = Color.White, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { contactToDelete = null }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }
}
