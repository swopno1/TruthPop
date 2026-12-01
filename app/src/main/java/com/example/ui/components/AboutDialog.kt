package com.example.ui.components

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ads.ConsentManager
import com.example.model.Language
import com.vivescriptsolutions.truthpop.BuildConfig
import com.vivescriptsolutions.truthpop.R

@Composable
fun AboutDialog(
    language: Language,
    isHapticsEnabled: Boolean,
    onToggleHaptics: () -> Unit,
    onDismiss: () -> Unit
) {
    val isBn = language == Language.BANGLA
    val context = LocalContext.current
    val activity = context as? Activity

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = if (isBn) "সম্পর্কে" else "About & Settings",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "TruthPop – Truth or Dare",
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (isBn) "সংস্করণ ${BuildConfig.VERSION_NAME}" else "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Haptic feedback preference toggle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("haptic_toggle_button")
                        .clickable { onToggleHaptics() }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 56.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (isHapticsEnabled) R.drawable.ic_vibration
                                    else R.drawable.ic_vibration_off
                                ),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (isBn) "হ্যাপটিক ভাইব্রেশন" else "Haptic Feedback",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (isBn) "ট্যাপ করার সময় হালকা কম্পন" else "Subtle vibration on card taps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = isHapticsEnabled,
                            onCheckedChange = { onToggleHaptics() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (isBn) "প্রস্তুতকারক: ViveScript Solutions LLC" else "Developed by ViveScript Solutions LLC",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "https://www.vivescriptsolutions.com/",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "support@vivescriptsolutions.com",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "© 2026 ViveScript Solutions LLC.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isBn)
                        "সোর্স কোড MIT লাইসেন্সের অধীনে উন্মুক্ত। অ্যাপের নাম, লোগো, আইকন, স্ক্রিনশট, ট্রেডমার্ক ও ব্র্যান্ডিং ViveScript Solutions LLC-এর সম্পত্তি — MIT লাইসেন্সের অন্তর্ভুক্ত নয়।"
                    else
                        "The source code is licensed under the MIT License. The app name, logo, icons, screenshots, trademarks, and associated branding are proprietary property of ViveScript Solutions LLC and are not licensed under the MIT License.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (isBn) "গোপনীয়তা ও নিরাপত্তা" else "Privacy & Safety",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isBn)
                                "• ১০০% অফলাইন গেমপ্লে — ইন্টারনেট ছাড়াই যেকোনো জায়গায় খেলা যায়।\n• কোনো অ্যাকাউন্টের প্রয়োজন নেই — আপনার প্রিয় প্রম্পট ও সেটিংস ডিভাইসেই থাকে; বিজ্ঞাপনের জন্য Google AdMob ডিভাইস শনাক্তকারী ব্যবহার করতে পারে।\n• চাপমুক্ত খেলা — প্রতিটি ডেয়ার ঐচ্ছিক, ইচ্ছেমতো স্কিপ করা যায়।"
                            else
                                "• 100% offline gameplay — play anywhere with no Wi-Fi required.\n• No account required — favorites and settings stay on your device; Google AdMob may use device identifiers for ads.\n• Pressure-free fun — every dare is optional and you can skip freely anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (activity != null && ConsentManager.isPrivacyOptionsRequired(context)) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { ConsentManager.showPrivacyOptions(activity) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("privacy_options_button")
                    ) {
                        Text(
                            text = if (isBn) "গোপনীয়তা ও সম্মতি সেটিংস" else "Privacy & Consent Settings",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("about_dialog_close_button")
            ) {
                Text(
                    text = if (isBn) "ঠিক আছে" else "Done",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}
