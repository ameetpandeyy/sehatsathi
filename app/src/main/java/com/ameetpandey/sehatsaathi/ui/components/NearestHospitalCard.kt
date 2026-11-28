package com.ameetpandey.sehatsaathi.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ameetpandey.sehatsaathi.R
import com.ameetpandey.sehatsaathi.model.AppLanguage
import com.ameetpandey.sehatsaathi.model.SehatSaathiUiState
import com.ameetpandey.sehatsaathi.ui.theme.SehatTheme
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NearestHospitalCard(
    state: SehatSaathiUiState,
    onDetectLocation: () -> Unit,
    onSpeakNearestHospital: (() -> Unit)? = null,
    onSelectNearestFacility: (() -> Unit)? = null,
    onOpen3DCareMap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val clinical = SehatTheme.clinical
    val facility = state.nearestSuggestedFacility

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (facility != null) 1.4.dp else 1.dp,
            color = if (facility != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else clinical.subtleDivider
        ),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("nearest_hospital_card")
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalHospital,
                            contentDescription = stringResource(R.string.cd_nearest_hospital),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "नज़दीकी सरकारी अस्पताल"
                            } else {
                                "जवळचे सरकारी रुग्णालय"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Nearest Public Health Facility",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (facility != null && !state.isDetectingLocation) {
                    IconButton(
                        onClick = onDetectLocation,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("refresh_location_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = stringResource(R.string.cd_detect_location),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (state.locationStatusMessage != null) {
                StatusRecoveryBanner(message = state.locationStatusMessage)
            }

            if (state.isDetectingLocation) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(
                                text = if (lang == AppLanguage.HINDI) {
                                    "आपका शहर और नज़दीकी अस्पताल खोज रहे हैं…"
                                } else {
                                    "तुमचे शहर आणि जवळचे रुग्णालय शोधत आहोत…"
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Detecting current city via device location…",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (facility == null) {
                Text(
                    text = if (lang == AppLanguage.HINDI) {
                        "अपना शहर पहचानें ताकि भारत के प्रमुख सरकारी अस्पतालों में से सबसे नज़दीकी सुविधा तुरंत दिखाई जा सके।"
                    } else {
                        "तुमचे शहर ओळखा जेणेकरून भारतातील प्रमुख सरकारी रुग्णालयांपैकी सर्वात जवळचे रुग्णालय लगेच दिसेल."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = onDetectLocation,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detect_location_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = stringResource(R.string.cd_detect_location),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.HINDI) {
                            "शहर पहचानें और अस्पताल खोजें • Detect City"
                        } else {
                            "शहर ओळखा आणि रुग्णालय शोधा • Detect City"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                // Detected City & Distance Pills
                val cityDisplay = buildString {
                    val detected = state.detectedCity?.takeIf { it.isNotBlank() } ?: facility.cityName.romanized
                    append(detected)
                    val region = state.detectedState?.takeIf { it.isNotBlank() && !it.equals(detected, ignoreCase = true) }
                        ?: facility.stateName.romanized
                    if (region.isNotBlank()) {
                        append(", ")
                        append(region)
                    }
                }

                val distanceText = state.nearestDistanceKm?.let { km ->
                    when {
                        km < 12.0 -> if (lang == AppLanguage.HINDI) "आपके शहर में • Nearby" else "तुमच्या शहरात • Nearby"
                        km < 100.0 -> String.format(Locale.US, "~%.1f km", km)
                        else -> String.format(Locale.US, "~%.0f km", km)
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = clinical.safeContainer,
                        border = BorderStroke(1.dp, clinical.safeBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocationCity,
                                contentDescription = null,
                                tint = clinical.safe,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = cityDisplay,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = clinical.safe
                            )
                        }
                    }

                    if (distanceText != null) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = clinical.accentContainer
                        ) {
                            Text(
                                text = distanceText,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = clinical.accent,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = facility.careLevelBadge.devanagari,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Suggested Public Hospital Details
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.dp, clinical.subtleDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BilingualBlock(
                            text = facility.name,
                            primaryStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            helperStyle = MaterialTheme.typography.bodySmall,
                            primaryColor = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "${facility.cityName.devanagari} • ${facility.cityName.romanized} • PIN ${facility.pinCode}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider(color = clinical.subtleDivider.copy(alpha = 0.7f))

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Place,
                                contentDescription = null,
                                tint = clinical.accent,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            BilingualBlock(
                                text = facility.landmark,
                                primaryStyle = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                helperStyle = MaterialTheme.typography.labelSmall
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(16.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = facility.opdHours.devanagari,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = facility.emergencyHours.devanagari,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = clinical.safe
                                )
                            }
                        }
                    }
                }

                // Action Buttons
                if (onSelectNearestFacility != null) {
                    Button(
                        onClick = onSelectNearestFacility,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("select_nearest_facility_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "यही अस्पताल चुनें • Use Nearest Hospital"
                            } else {
                                "हेच रुग्णालय निवडा • Use Nearest Hospital"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else if (onSpeakNearestHospital != null) {
                    OutlinedButton(
                        onClick = onSpeakNearestHospital,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("listen_nearest_hospital_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (lang == AppLanguage.HINDI) {
                                "अस्पताल की जानकारी सुनें • Listen"
                            } else {
                                "रुग्णालयाची माहिती ऐका • Listen"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (onOpen3DCareMap != null) {
                OutlinedButton(
                    onClick = onOpen3DCareMap,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("open_3d_care_map_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.3.dp, clinical.accent.copy(alpha = 0.75f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = stringResource(R.string.cd_map_3d_toggle),
                        tint = clinical.accent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (lang == AppLanguage.HINDI) {
                            "3D मैप: सभी अस्पताल, क्लिनिक व लैब (सरकारी/प्राइवेट)"
                        } else {
                            "3D मॅप: सर्व रुग्णालय, क्लिनिक व लॅब (सरकारी/खाजगी)"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = clinical.accent
                    )
                }
            }
        }
    }
}
