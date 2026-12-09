package com.accidentguard.hospitalmodule.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.accidentguard.hospitalmodule.models.HospitalProfile
import com.accidentguard.hospitalmodule.theme.CardBorder
import com.accidentguard.hospitalmodule.theme.DeepNavy
import com.accidentguard.hospitalmodule.theme.DividerColor
import com.accidentguard.hospitalmodule.theme.EmergencyRed
import com.accidentguard.hospitalmodule.theme.EmergencyRedBg
import com.accidentguard.hospitalmodule.theme.EmergencyRedText
import com.accidentguard.hospitalmodule.theme.HealthcareBackground
import com.accidentguard.hospitalmodule.theme.MedicalBlue
import com.accidentguard.hospitalmodule.theme.MedicalBlueLight
import com.accidentguard.hospitalmodule.theme.SuccessGreenBg
import com.accidentguard.hospitalmodule.theme.SuccessGreenText
import com.accidentguard.hospitalmodule.theme.TextPrimary
import com.accidentguard.hospitalmodule.theme.TextSecondary
import com.accidentguard.hospitalmodule.theme.White
import com.accidentguard.hospitalmodule.ui.components.HospitalBottomNavigation
import com.accidentguard.hospitalmodule.ui.components.HospitalCard
import com.accidentguard.hospitalmodule.ui.components.HospitalGradientTopBar
import com.accidentguard.hospitalmodule.ui.components.HospitalOutlinedButton
import com.accidentguard.hospitalmodule.ui.components.PurpleGradientButton
import com.accidentguard.hospitalmodule.ui.components.StatusPillBadge
import kotlinx.coroutines.launch

@Composable
fun HospitalProfileScreen(
    profile: HospitalProfile,
    currentRoute: String,
    onBack: () -> Unit,
    onNavigateBottomTab: (String) -> Unit,
    onUpdateProfile: (HospitalProfile) -> Unit,
    onLogout: (() -> Unit)? = null
) {
    var isEditing by remember { mutableStateOf(false) }
    var name by remember(profile) { mutableStateOf(profile.name) }
    var isActive by remember(profile) { mutableStateOf(profile.isActive) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    var address by remember(profile) { mutableStateOf(profile.address) }
    var city by remember(profile) { mutableStateOf(profile.city) }
    var latitude by remember(profile) { mutableStateOf(profile.latitude) }
    var longitude by remember(profile) { mutableStateOf(profile.longitude) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = HealthcareBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HospitalGradientTopBar(
                title = "Hospital Profile",
                subtitle = "Facility & Operations Status",
                onNavigationClick = onBack,
                actions = {
                    IconButton(onClick = {
                        if (isEditing) {
                            name = profile.name
                            isActive = profile.isActive
                            email = profile.email
                            phone = profile.phone
                            address = profile.address
                            city = profile.city
                            latitude = profile.latitude
                            longitude = profile.longitude
                        }
                        isEditing = !isEditing
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = White)
                    }
                }
            )
        },
        bottomBar = {
            HospitalBottomNavigation(
                currentRoute = currentRoute,
                onNavigate = onNavigateBottomTab
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            HospitalCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(MedicalBlueLight, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalHospital,
                            contentDescription = null,
                            tint = MedicalBlue,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        StatusPillBadge(
                            text = if (profile.isActive) "Online • Active" else "Offline • Inactive",
                            backgroundColor = if (profile.isActive) SuccessGreenBg else EmergencyRedBg,
                            textColor = if (profile.isActive) SuccessGreenText else EmergencyRedText
                        )
                    }
                }
            }

            if (!isEditing) {
                HospitalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        ProfileInfoRow(Icons.Rounded.Email, "Email", profile.email.ifBlank { "Not configured" })
                        HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp))
                        ProfileInfoRow(Icons.Rounded.Phone, "Phone", profile.phone.ifBlank { "Not configured" })
                        HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp))
                        ProfileInfoRow(Icons.Rounded.LocationOn, "Address", profile.address.ifBlank { "Not configured" })
                        HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp))
                        ProfileInfoRow(Icons.Rounded.LocationCity, "City", profile.city.ifBlank { "Not configured" })
                        HorizontalDivider(color = DividerColor, modifier = Modifier.padding(vertical = 12.dp))
                        ProfileInfoRow(
                            Icons.Rounded.MyLocation,
                            "GPS Coordinates",
                            "${profile.latitude}, ${profile.longitude}"
                        )
                    }
                }

                PurpleGradientButton(
                    text = "Edit Hospital Profile",
                    onClick = { isEditing = true },
                    leadingIcon = Icons.Rounded.Edit,
                    modifier = Modifier.fillMaxWidth()
                )

                if (onLogout != null) {
                    HospitalOutlinedButton(
                        text = "Logout Session",
                        onClick = onLogout,
                        borderColor = EmergencyRed,
                        textColor = EmergencyRed,
                        leadingIcon = Icons.AutoMirrored.Rounded.Logout,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                HospitalCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Hospital Online Status",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepNavy
                            )
                            Switch(
                                checked = isActive,
                                onCheckedChange = { isActive = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = White,
                                    checkedTrackColor = MedicalBlue
                                )
                            )
                        }

                        ProfileEditField("Hospital Name", name) { name = it }
                        ProfileEditField("Email", email) { email = it }
                        ProfileEditField("Phone", phone) { phone = it }
                        ProfileEditField("Address", address) { address = it }
                        ProfileEditField("City", city) { city = it }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileEditField("Latitude", latitude, Modifier.weight(1f)) { latitude = it }
                            ProfileEditField("Longitude", longitude, Modifier.weight(1f)) { longitude = it }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HospitalOutlinedButton(
                        text = "Cancel",
                        onClick = {
                            name = profile.name
                            isActive = profile.isActive
                            email = profile.email
                            phone = profile.phone
                            address = profile.address
                            city = profile.city
                            latitude = profile.latitude
                            longitude = profile.longitude
                            isEditing = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                    PurpleGradientButton(
                        text = "Save Changes",
                        leadingIcon = Icons.Rounded.Check,
                        onClick = {
                            if (name.isBlank() || email.isBlank() || phone.isBlank()) {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Name, email, and phone are required.")
                                }
                            } else {
                                onUpdateProfile(
                                    profile.copy(
                                        name = name.trim(),
                                        isActive = isActive,
                                        email = email.trim(),
                                        phone = phone.trim(),
                                        address = address.trim(),
                                        city = city.trim(),
                                        latitude = latitude.trim(),
                                        longitude = longitude.trim()
                                    )
                                )
                                isEditing = false
                                scope.launch {
                                    snackbarHostState.showSnackbar("Hospital profile updated.")
                                }
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(MedicalBlueLight, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MedicalBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, fontSize = 12.sp, color = TextSecondary)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
        }
    }
}

@Composable
private fun ProfileEditField(
    label: String,
    value: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MedicalBlue,
            unfocusedBorderColor = CardBorder,
            focusedLabelColor = MedicalBlue,
            focusedContainerColor = White,
            unfocusedContainerColor = White
        ),
        modifier = modifier
    )
}
