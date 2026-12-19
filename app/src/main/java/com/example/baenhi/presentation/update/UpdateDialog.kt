package com.example.baenhi.presentation.update

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.data.update.UpdateManager
import com.example.baenhi.data.update.UpdateManager.UpdateState
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.presentation.common.AppPill
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.rememberAppColors

/**
 * The install modal shown when a GitHub release has been downloaded.
 * Built on the shared [AppDialog] shell so it matches every other modal.
 */
@Composable
fun UpdateInstallDialog(
    state: UpdateState,
    onDismiss: () -> Unit,
    onInstall: () -> Unit,
    onOpenPermissionSettings: () -> Unit,
    onOpenReleasePage: () -> Unit,
    onRetry: () -> Unit
) {
    val release = state.release ?: return
    val colors = rememberAppColors()
    val isBn = LocalUserSettings.current.appLanguage != "en"
    val context = LocalContext.current
    val canInstall = UpdateManager.isAutoInstallAllowed(context)

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "নতুন আপডেট প্রস্তুত" else "Update ready",
        subtitle = "Baenhi ${release.versionLabel}",
        badge = if (isBn) "🎉 GitHub রিলিজ" else "🎉 GitHub release",
        style = AppDialogStyle.Centered,
        scrollable = false,
        testTag = "update_install_dialog",
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text(if (isBn) "পরে" else "Later")
                }
                if (state.phase == UpdateManager.Phase.Error) {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier.weight(1.2f).heightIn(min = 48.dp)
                    ) {
                        Text(if (isBn) "আবার চেষ্টা" else "Retry")
                    }
                } else if (canInstall) {
                    Button(
                        onClick = onInstall,
                        modifier = Modifier.weight(1.4f).heightIn(min = 48.dp)
                    ) {
                        Text(if (isBn) "এখনই ইনস্টল" else "Install now")
                    }
                } else {
                    Button(
                        onClick = onOpenPermissionSettings,
                        modifier = Modifier.weight(1.4f).heightIn(min = 48.dp)
                    ) {
                        Text(if (isBn) "অনুমতি দিন" else "Allow installs")
                    }
                }
            }
        }
    ) {
        // Hero fills the page — no big empty area above (2026-12-18).
        Box(
            Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎉", fontSize = 84.sp)
                Spacer(Modifier.size(10.dp))
                Text(
                    if (isBn) "নতুন ভার্সন এসেছে!" else "A new version is here!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colors.textPrimary
                )
                Text(
                    "Baenhi ${release.versionLabel}",
                    fontSize = 15.sp,
                    color = colors.textSecondary
                )
            }
        }
        // Version transition row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.primaryPillBg, AppShape.card)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.installedVersion, style = MaterialTheme.typography.titleMedium, color = colors.textSecondary)
                Text(if (isBn) "বর্তমান" else "Installed", style = AppTextStyles.caption(), color = colors.textSecondary)
            }
            IconArrow(color = colors.primary)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(release.versionLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.primary)
                Text(if (isBn) "নতুন" else "New", style = AppTextStyles.caption(), color = colors.primary)
            }
        }

        when (state.phase) {
            UpdateManager.Phase.Downloading, UpdateManager.Phase.Available -> {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(
                        progress = { (state.progress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.primary
                    )
                    Text(
                        if (isBn) "ব্যাকগ্রাউন্ডে ডাউনলোড হচ্ছে… ${state.progress}%"
                        else "Downloading in the background… ${state.progress}%",
                        style = AppTextStyles.caption(),
                        color = colors.textSecondary
                    )
                }
            }
            UpdateManager.Phase.Error -> {
                Surface(color = colors.fridayColor.copy(alpha = 0.12f), shape = AppShape.small) {
                    Text(
                        text = if (isBn) "ডাউনলোড ব্যর্থ: ${state.error ?: ""}" else "Download failed: ${state.error ?: ""}",
                        style = AppTextStyles.cardBody(),
                        color = colors.fridayColor,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            else -> {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppPill(if (isBn) "✓ ডাউনলোড সম্পন্ন" else "✓ Downloaded")
                    val size = UpdateManager.formatSize(release.downloadSize)
                    if (size.isNotEmpty()) Text(size, style = AppTextStyles.caption(), color = colors.textSecondary)
                    if (!release.publishedAt.isBlank()) {
                        Text(
                            UpdateManager.formatReleaseDate(release.publishedAt),
                            style = AppTextStyles.caption(),
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        if (release.notes.isNotBlank()) {
            Text(
                if (isBn) "নতুন কী আছে" else "What's new",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = release.notes.trim().take(1500),
                    style = AppTextStyles.cardBody(),
                    color = colors.textPrimary
                )
            }
        }

        if (!canInstall) {
            Surface(color = colors.todayBg, shape = AppShape.small) {
                Text(
                    text = if (isBn) "ইনস্টল করতে একবার “Install unknown apps” অনুমতি দিতে হবে।"
                    else "Android needs one-time permission to install updates from Baenhi.",
                    style = AppTextStyles.caption(),
                    color = colors.textPrimary,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        TextButton(onClick = onOpenReleasePage, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(if (isBn) "GitHub-এ রিলিজ দেখুন" else "View release on GitHub", color = colors.primary)
        }
    }
}

@Composable
private fun IconArrow(color: androidx.compose.ui.graphics.Color) {
    Text("→", style = MaterialTheme.typography.titleLarge, color = color, modifier = Modifier.padding(horizontal = 8.dp))
}

/** Compact settings row content used to show update status inside Settings. */
@Composable
fun UpdateStatusBadge(state: UpdateState) {
    val colors = rememberAppColors()
    val isBn = com.example.baenhi.data.datastore.LocalUserSettings.current.appLanguage != "en"
    when (state.phase) {
        UpdateManager.Phase.Checking -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = colors.primary)
            Spacer(Modifier.size(6.dp))
            Text(if (isBn) "চেক হচ্ছে…" else "Checking…", style = AppTextStyles.caption(), color = colors.textSecondary)
        }
        UpdateManager.Phase.Downloading -> Text(
            if (isBn) "ডাউনলোড ${state.progress}%" else "Downloading ${state.progress}%",
            style = AppTextStyles.caption(),
            color = colors.primary
        )
        UpdateManager.Phase.Ready -> AppPill(if (isBn) "ইনস্টলের জন্য প্রস্তুত" else "Ready to install")
        UpdateManager.Phase.UpToDate -> Text(if (isBn) "সর্বশেষ সংস্করণ" else "Latest version", style = AppTextStyles.caption(), color = colors.textSecondary)
        else -> Box(Modifier.size(0.dp))
    }
}
