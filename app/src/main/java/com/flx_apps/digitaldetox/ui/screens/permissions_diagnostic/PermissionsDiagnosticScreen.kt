package com.flx_apps.digitaldetox.ui.screens.permissions_diagnostic

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.flx_apps.digitaldetox.R
import com.flx_apps.digitaldetox.util.NavigationUtil

/**
 * Screen that checks and displays the status of key Android permissions/settings
 * that DetoxDroid relies on, with direct shortcuts to the relevant system settings.
 * Accessible from the main UI via the "Permissões" top-app-bar action.
 */
@Composable
fun PermissionsDiagnosticScreen() {
    val context = LocalContext.current
    val activity = LocalActivity.current as? ComponentActivity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.permissions_diagnostic_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // --- Accessibility service ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.permissions_diagnostic_accessibility_service),
                modifier = Modifier.weight(1f)
            )
            Text(text = "—")
        }
        Button(
            onClick = { NavigationUtil.openAccessibilitySettings(context) }
        ) {
            Text(text = "Ver/ativar")
        }
        Text(
            text = stringResource(R.string.permissions_diagnostic_accessibility_service_disabled),
            style = MaterialTheme.typography.bodyMedium
        )

        // --- Restricted settings (Android 13+) ---
        val is13Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.permissions_diagnostic_restricted_settings),
                modifier = Modifier.weight(1f)
            )
            Text(text = if (is13Plus) "—" else "N/A (Android < 13)")
        }
        if (is13Plus) {
            Button(
                onClick = {
                    val intent = Intent(Settings.ACTION_APP_DETAILS_SETTINGS).apply {
                        data = Uri.parse("package:${context.packageName}")
                    }
                    (activity ?: context).startActivity(intent)
                }
            ) {
                Text(text = "Ver/ajustar")
            }
            Text(
                text = stringResource(R.string.permissions_diagnostic_restricted_settings_disabled),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // --- Battery / Doze exemption ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.permissions_diagnostic_battery_exemption),
                modifier = Modifier.weight(1f)
            )
            Text(text = "—")
        }
        Button(
            onClick = {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATIONS_SETTINGS)
                (activity ?: context).startActivity(intent)
            }
        ) {
            Text(text = "Ver/otimizar")
        }
        Text(
            text = stringResource(R.string.permissions_diagnostic_battery_exemption_disabled),
            style = MaterialTheme.typography.bodyMedium
        )

        // --- Autostart / background launch (OEM-aware) ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.permissions_diagnostic_autostart),
                modifier = Modifier.weight(1f)
            )
            Text(text = "—")
        }
        Text(
            text = stringResource(R.string.permissions_diagnostic_autostart_disabled),
            style = MaterialTheme.typography.bodyMedium
        )

        // --- Recents / keep in memory ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.permissions_diagnostic_recents_memory),
                modifier = Modifier.weight(1f)
            )
            Text(text = "—")
        }
        Text(
            text = stringResource(R.string.permissions_diagnostic_recents_memory_guidance),
            style = MaterialTheme.typography.bodyMedium
        )

        // --- Open system settings page ---
        Button(
            onClick = {
                val intent = Intent(Settings.ACTION_SETTINGS)
                (activity ?: context).startActivity(intent)
            }
        ) {
            Text(text = "Abrir todas as configurações do sistema")
        }
    }
}
