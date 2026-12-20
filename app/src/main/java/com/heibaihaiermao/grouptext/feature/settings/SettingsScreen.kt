package com.heibaihaiermao.grouptext.feature.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.heibaihaiermao.grouptext.core.design.GroupTextColors
import com.heibaihaiermao.grouptext.core.design.ScreenFrame

private data class CountryOption(
    val isoCode: String,
    val name: String,
    val callingCode: String
)

private val countryOptions = listOf(
    CountryOption("CA", "Canada", "+1"),
    CountryOption("US", "United States", "+1"),
    CountryOption("GB", "United Kingdom", "+44"),
    CountryOption("AU", "Australia", "+61"),
    CountryOption("NZ", "New Zealand", "+64"),
    CountryOption("IN", "India", "+91"),
    CountryOption("PK", "Pakistan", "+92"),
    CountryOption("BD", "Bangladesh", "+880"),
    CountryOption("CN", "China", "+86"),
    CountryOption("HK", "Hong Kong", "+852"),
    CountryOption("JP", "Japan", "+81"),
    CountryOption("KR", "South Korea", "+82"),
    CountryOption("PH", "Philippines", "+63"),
    CountryOption("SG", "Singapore", "+65"),
    CountryOption("MY", "Malaysia", "+60"),
    CountryOption("ID", "Indonesia", "+62"),
    CountryOption("TH", "Thailand", "+66"),
    CountryOption("FR", "France", "+33"),
    CountryOption("DE", "Germany", "+49"),
    CountryOption("IE", "Ireland", "+353"),
    CountryOption("IT", "Italy", "+39"),
    CountryOption("NL", "Netherlands", "+31"),
    CountryOption("ES", "Spain", "+34"),
    CountryOption("AE", "United Arab Emirates", "+971"),
    CountryOption("MX", "Mexico", "+52"),
    CountryOption("BR", "Brazil", "+55"),
    CountryOption("ZA", "South Africa", "+27")
)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val activeSubscriptions by viewModel.activeSubscriptions.collectAsStateWithLifecycle()
    val selectedCountry = countryOptions.firstOrNull { it.isoCode == preferences.defaultCountryIso }
        ?: countryOptions.first()

    var hasPhoneStatePermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_PHONE_STATE
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var simMenuExpanded by remember { mutableStateOf(false) }
    var countryMenuExpanded by remember { mutableStateOf(false) }
    var aboutDialogVisible by remember { mutableStateOf(false) }
    var phonePermissionDialogVisible by remember { mutableStateOf(false) }

    val phoneStatePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPhoneStatePermission = granted
        if (granted) {
            viewModel.refreshActiveSubscriptions()
            simMenuExpanded = true
        } else {
            phonePermissionDialogVisible = true
        }
    }

    LaunchedEffect(hasPhoneStatePermission) {
        if (hasPhoneStatePermission) viewModel.refreshActiveSubscriptions()
    }

    val selectedSimLabel = when (preferences.simSelectionMode) {
        com.heibaihaiermao.grouptext.domain.model.SimSelectionMode.DEVICE_DEFAULT -> "Device default SIM"
        com.heibaihaiermao.grouptext.domain.model.SimSelectionMode.EXPLICIT_SUBSCRIPTION -> {
            if (!hasPhoneStatePermission) {
                "Previously selected SIM"
            } else {
                activeSubscriptions.firstOrNull {
                    it.subscriptionId == preferences.explicitSubscriptionId
                }?.displayLabel ?: "Previously selected SIM unavailable"
            }
        }
    }

    ScreenFrame(
        title = "Settings",
        reserveBackControl = true,
        compactTitle = true
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SettingsSection(title = "SMS Settings") {
                SettingsFieldLabel("Default SMS SIM")
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            val permissionIsGranted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.READ_PHONE_STATE
                            ) == PackageManager.PERMISSION_GRANTED
                            hasPhoneStatePermission = permissionIsGranted
                            if (permissionIsGranted) {
                                viewModel.refreshActiveSubscriptions()
                                simMenuExpanded = true
                            } else {
                                phoneStatePermissionLauncher.launch(Manifest.permission.READ_PHONE_STATE)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, GroupTextColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GroupTextColors.Page,
                            contentColor = GroupTextColors.MainText
                        )
                    ) {
                        Text(selectedSimLabel, modifier = Modifier.weight(1f), fontSize = 14.sp)
                        Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = simMenuExpanded,
                        onDismissRequest = { simMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Device default SIM", fontSize = 14.sp) },
                            onClick = {
                                viewModel.useDeviceDefaultSim()
                                simMenuExpanded = false
                            }
                        )
                        if (activeSubscriptions.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "No active SIM subscriptions found.",
                                        fontSize = 12.sp,
                                        color = GroupTextColors.SecondaryText
                                    )
                                },
                                enabled = false,
                                onClick = {}
                            )
                        } else {
                            activeSubscriptions.forEach { subscription ->
                                DropdownMenuItem(
                                    text = { Text(subscription.displayLabel, fontSize = 14.sp) },
                                    onClick = {
                                        viewModel.selectSubscription(subscription.subscriptionId)
                                        simMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                Text(
                    if (hasPhoneStatePermission) {
                        "Choose which SIM to use for outgoing messages. GroupText lists active SIMs available on this device."
                    } else {
                        "Allow Phone permission when opening this selector so GroupText can list active SIM subscriptions. Device default SIM remains available without it."
                    },
                    style = settingsHelperTextStyle()
                )
                SettingsInfoRow(label = "SMS permission", value = "Managed by Android")
            }

            SettingsSection(title = "Contact Settings") {
                SettingsFieldLabel("Default country")
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { countryMenuExpanded = true },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, GroupTextColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = GroupTextColors.Page,
                            contentColor = GroupTextColors.MainText
                        )
                    ) {
                        Text(
                            "${selectedCountry.name} (${selectedCountry.callingCode})",
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp
                        )
                        Icon(Icons.Outlined.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = countryMenuExpanded,
                        onDismissRequest = { countryMenuExpanded = false }
                    ) {
                        countryOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text("${option.name} (${option.callingCode})", fontSize = 14.sp) },
                                onClick = {
                                    viewModel.setDefaultCountryIso(option.isoCode)
                                    countryMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                Text(
                    "Local numbers use ${selectedCountry.name} ${selectedCountry.callingCode}. Numbers entered without an international code use this setting.",
                    style = settingsHelperTextStyle()
                )
                SettingsInfoRow(label = "Phone matching", value = "Normalized digits")
            }

            SettingsSection(title = "Application") {
                SettingsInfoRow(label = "Storage", value = "Local on this device")
                SettingsInfoRow(label = "Version", value = "0.1.0")
                Row(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "About GroupText",
                        modifier = Modifier.weight(1f),
                        color = GroupTextColors.MainText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    TextButton(onClick = { aboutDialogVisible = true }) {
                        Text("View", color = GroupTextColors.Brand, fontSize = 13.sp)
                        Spacer(Modifier.width(2.dp))
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = GroupTextColors.Brand)
                    }
                }
            }
        }
    }

    if (phonePermissionDialogVisible) {
        AlertDialog(
            onDismissRequest = { phonePermissionDialogVisible = false },
            title = { Text("Allow SIM access") },
            text = {
                Text(
                    "GroupText uses Phone permission only to list active SIM subscriptions for the SIM selector. You can continue using Device default SIM without granting it."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        phonePermissionDialogVisible = false
                        context.startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                        )
                    }
                ) {
                    Text("Open app settings")
                }
            },
            dismissButton = {
                TextButton(onClick = { phonePermissionDialogVisible = false }) {
                    Text("Not now")
                }
            }
        )
    }

    if (aboutDialogVisible) {
        AlertDialog(
            onDismissRequest = { aboutDialogVisible = false },
            title = { Text("About GroupText") },
            text = {
                Text(
                    "Organize once. Select your audience. Write once. Send privately.\n\nGroupText keeps your contacts, groups, templates, preferences, and send summaries on this device. Each recipient receives a separate one-to-one SMS."
                )
            },
            confirmButton = {
                TextButton(onClick = { aboutDialogVisible = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = {
        Text(
            title,
            color = GroupTextColors.MainText,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        content()
    })
}

@Composable
private fun SettingsInfoRow(label: String, value: String) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().height(42.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                label,
                modifier = Modifier.weight(1f),
                color = GroupTextColors.SecondaryText,
                fontSize = 13.sp
            )
            Text(
                value,
                color = GroupTextColors.MainText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        HorizontalDivider(color = GroupTextColors.Border)
    }
}

@Composable
private fun SettingsFieldLabel(text: String) {
    Text(
        text,
        color = GroupTextColors.MainText,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun settingsHelperTextStyle() = MaterialTheme.typography.bodySmall.copy(
    color = GroupTextColors.SecondaryText,
    fontSize = 11.sp,
    lineHeight = 16.sp
)