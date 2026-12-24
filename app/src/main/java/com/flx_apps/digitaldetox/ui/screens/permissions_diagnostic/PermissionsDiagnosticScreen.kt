package com.flx_apps.digitaldetox.ui.screens.permissions_diagnostic

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.flx_apps.digitaldetox.R
import com.flx_apps.digitaldetox.util.NavigationUtil
import kotlin.random.Random

/** Screen that checks and displays the status of key Android permissions/settings
 * that DetoxDroid relies on, with direct shortcuts to the relevant system settings.
 * Accessible from the main UI via the "Permissões" top‑app‑bar action.
 */
@Composable
fun PermissionsDiagnosticScreen() {
    val context = LocalContext.current
    val activity = LocalActivity.current as ComponentActivity

    // We will simply open the relevant system settings; real "enabled" detection would
    // require AccessibilityManager, PowerManager, etc., which is out of scope for this PR.
    // The screen therefore shows placeholders and launches the appropriate Settings page.

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        arrangement = Arrangement.Center,
        verticalArrangement = Arrangement.SpacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.permissions_diagnostic_title),
            style = androidx.compose.material3.Typography.h5,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // --- Accessibility service ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            arrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.permissions_diagnostic_accessibility_service))
            // Placeholder; real status would be obtained via AccessibilityManager.
            Text(text = "—")
        }
        androidx.compose.material3.Button(
            onClick = {
                NavigationUtil.openAccessibilitySettings(context)
            }
        ) {
            Text(text = "Ver/ativar")
        }
        Text(
            text = stringResource(
                R.string.permissions_diagnostic_accessibility_service_disabled
            ).replace("%s", "intent://settings/accessibility"),
            style = androidx.compose.material3.Typography.body2,
            modifier = Modifier.padding(top = 4.dp)
        )

        // --- Restricted settings (Android 13+) ---
        val sdk = Build.VERSION.SDK_INT
        val is13Plus = sdk >= Build.VERSION_CODES.TIRAMISU
        Row(
            modifier = Modifier.fillMaxWidth(),
            arrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.permissions_diagnostic_restricted_settings))
            Text(text = if (is13Plus) "—" else "N/A (Android < 13)")
        }
        if (is13Plus) {
            androidx.compose.material3.Button(
                onClick = {
                    // Open the "Digital Wellbeing & parental controls" / restricted settings page.
                    val intent = new Intent(Settings.ACTION_APP_DETAILS_SETTINGS)
                    intent.data = android.net.Uri.parse("package:" + context.packageName)
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    activity.startActivity(intent)
                }
            ) {
                Text(text = "Ver/ajustar")
            }
            Text(
                text = stringResource(
                    R.string.permissions_diagnostic_restricted_settings_disabled
                ).replace("%s", "intent://settings/restrictions"),
                style = androidx.compose.material3.Typography.body2,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // --- Battery / Doze exemption ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            arrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.permissions_diagnostic_battery_exemption))
            Text(text = "—")
        }
        androidx.compose.material3.Button(
            onClick = {
                val intent = new Intent(android.provider.Settings.ACTION_IGNORE_BATTERY_OPTIMIZATIONS_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
            }
        ) {
            Text(text = "Ver/otimizar")
        }
        Text(
            text = stringResource(
                R.string.permissions_diagnostic_battery_exemption_disabled
            ).replace("%s", "intent://settings/battery/optimization"),
            style = androidx.compose.material3.Typography.body2,
            modifier = Modifier.padding(top = 4.dp)
        )

        // --- Autostart / background launch (OEM‑aware) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            arrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.permissions_diagnostic_autostart))
            Text(text = "—")
        }
        // OEM-specific guidance shown as a simple text; real implementation would launch
        // the appropriate MIUI/Samsung/etc settings.
        Text(
            text = stringResource(
                R.string.permissions_diagnostic_autostart_disabled
            ).replace("%s", "https://support.xiaomi.com/").replace("%s2", "https://support.samsung.com/"),
            style = androidx.compose.material3.Typography.body2,
            modifier = Modifier.padding(top = 4.dp)
        )

        // --- Recents / keep in memory ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            arrangement = Arrangement.SpaceBetween
        ) {
            Text(text = stringResource(R.string.permissions_diagnostic_recents_memory))
            Text(text = "—")
        }
        Text(
            text = stringResource(
                R.string.permissions_diagnostic_recents_memory_guidance
            ),
            style = androidx.compose.material3.Typography.body2,
            modifier = Modifier.padding(top = 4.dp)
        )

        // --- Open system settings page ---
        androidx.compose.material3.Button(
            onClick = {
                val intent = new Intent(Settings.ACTION_SETTINGS)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                activity.startActivity(intent)
            }
        ) {
            Text(text = "Abrir todas as configurações do sistema")
        }
    }
}