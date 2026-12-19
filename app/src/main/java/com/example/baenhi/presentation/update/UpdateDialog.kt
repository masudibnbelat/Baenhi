package com.example.baenhi.presentation.update

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baenhi.R
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.data.update.UpdateManager
import com.example.baenhi.data.update.UpdateManager.UpdateState
import com.example.baenhi.presentation.common.AppDialog
import com.example.baenhi.presentation.common.AppDialogStyle
import com.example.baenhi.ui.theme.AppShape
import com.example.baenhi.ui.theme.AppTextStyles
import com.example.baenhi.ui.theme.rememberAppColors

/**
 * Update modal: gradient hero with the app logo, old -> new version chips,
 * scrollable release notes and a clear progress / ready / error state.
 * No X button — "পরে" or the system back dismisses it.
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
    val downloading = state.phase == UpdateManager.Phase.Downloading ||
        state.phase == UpdateManager.Phase.Available

    AppDialog(
        visible = true,
        onDismissRequest = onDismiss,
        title = if (isBn) "নতুন আপডেট" else "New update",
        subtitle = "Baenhi ${release.versionLabel}",
        style = AppDialogStyle.Centered,
        scrollable = false,
        showCloseButton = false,
        testTag = "update_install_dialog",
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isBn) "পরে" else "Later", color = colors.textPrimary)
                }
                Button(
                    onClick = when {
                        state.phase == UpdateManager.Phase.Error -> onRetry
                        canInstall -> onInstall
                        else -> onOpenPermissionSettings
                    },
                    enabled = !downloading,
                    modifier = Modifier.weight(1.5f).heightIn(min = 50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.SystemUpdateAlt, null, Modifier.size(19.dp))
                    Spacer(Modifier.size(8.dp))
                    Text(
                        when {
                            state.phase == UpdateManager.Phase.Error ->
                                if (isBn) "আবার চেষ্টা" else "Retry"
                            downloading ->
                                if (isBn) "ডাউনলোড হচ্ছে…" else "Downloading…"
                            canInstall ->
                                if (isBn) "আপডেট করুন" else "Update now"
                            else ->
                                if (isBn) "অনুমতি দিন" else "Allow installs"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) {
        // Gradient hero: logo, headline, version transition.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShape.card)
                .background(Brush.linearGradient(colors.heroGradientColors))
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_app_logo_vector),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(48.dp)
                )
            }
            Text(
                if (isBn) "নতুন ভার্সন এসেছে!" else "A new version is here!",
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.onHeroPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VersionChip(state.installedVersion, colors.onHeroSecondary)
                Text("→", color = colors.onHeroPrimary, fontWeight = FontWeight.Bold)
                VersionChip(release.versionLabel, colors.onHeroPrimary, bold = true)
            }
            val meta = listOf(
                UpdateManager.formatSize(release.downloadSize),
                if (release.publishedAt.isNotBlank())
                    UpdateManager.formatReleaseDate(release.publishedAt) else ""
            ).filter { it.isNotEmpty() }.joinToString("  •  ")
            if (meta.isNotEmpty()) {
                Text(meta, style = AppTextStyles.caption(), color = colors.onHeroSecondary)
            }
        }

        // State: progress / ready / error.
        when {
            downloading -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isBn) "ডাউনলোড হচ্ছে" else "Downloading",
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        "${state.progress}%",
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { (state.progress / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = colors.primary,
                    trackColor = colors.primaryPillBg
                )
            }
            state.phase == UpdateManager.Phase.Error -> Surface(
                color = colors.fridayColor.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                shape = AppShape.card,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.ErrorOutline, null, tint = colors.fridayColor)
                    Text(
                        (if (isBn) "ডাউনলোড ব্যর্থ: " else "Download failed: ") + (state.error ?: ""),
                        style = AppTextStyles.cardBody(),
                        color = colors.textPrimary
                    )
                }
            }
            else -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    Icons.Filled.CheckCircle, null,
                    tint = colors.primary, modifier = Modifier.size(20.dp)
                )
                Text(
                    if (isBn) "ডাউনলোড সম্পন্ন, ইনস্টলের জন্য প্রস্তুত"
                    else "Downloaded and ready to install",
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }
        }

        if (!canInstall && !downloading) {
            Surface(color = colors.accentPale, shape = AppShape.card, modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (isBn) "ইনস্টল করতে একবার “Install unknown apps” অনুমতি দিতে হবে।"
                    else "Android needs one-time permission to install updates from Baenhi.",
                    style = AppTextStyles.caption(),
                    color = colors.textPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Release notes.
        if (release.notes.isNotBlank()) {
            Text(
                if (isBn) "নতুন কী আছে" else "What's new",
                fontWeight = FontWeight.Bold,
                color = colors.primary
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AppShape.card)
                    .background(colors.accentPale.copy(alpha = 0.55f))
                    .border(1.dp, colors.border, AppShape.card)
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        release.notes.trim().take(3000),
                        style = AppTextStyles.cardBody(),
                        color = colors.textPrimary
                    )
                }
            }
        }

        TextButton(
            onClick = onOpenReleasePage,
            modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 44.dp)
        ) {
            Text(
                if (isBn) "GitHub-এ রিলিজ দেখুন" else "View release on GitHub",
                color = colors.primary
            )
        }
    }
}

@Composable
private fun VersionChip(text: String, color: Color, bold: Boolean = false) {
    Surface(shape = CircleShape, color = Color.White.copy(alpha = 0.18f)) {
        Text(
            text,
            color = color,
            fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold,
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

/** Compact update status line (settings card + elsewhere). */
@Composable
fun UpdateStatusBadge(state: UpdateState) {
    val colors = rememberAppColors()
    val isBn = LocalUserSettings.current.appLanguage != "en"
    val (icon, text, tint) = when (state.phase) {
        UpdateManager.Phase.Checking -> Triple(null, if (isBn) "চেক হচ্ছে…" else "Checking…", colors.textSecondary)
        UpdateManager.Phase.Downloading -> Triple(
            Icons.Filled.SystemUpdateAlt,
            if (isBn) "ডাউনলোড হচ্ছে ${state.progress}%" else "Downloading ${state.progress}%",
            colors.primary
        )
        UpdateManager.Phase.Ready -> Triple(
            Icons.Filled.CheckCircle,
            if (isBn) "নতুন আপডেট ইনস্টলের জন্য প্রস্তুত" else "Update ready to install",
            colors.primary
        )
        UpdateManager.Phase.Available -> Triple(
            Icons.Filled.SystemUpdateAlt,
            if (isBn) "নতুন আপডেট পাওয়া গেছে" else "New update available",
            colors.primary
        )
        UpdateManager.Phase.UpToDate -> Triple(
            Icons.Filled.CheckCircle,
            if (isBn) "আপনি সর্বশেষ সংস্করণে আছেন" else "You're on the latest version",
            colors.textSecondary
        )
        UpdateManager.Phase.Error -> Triple(
            Icons.Filled.ErrorOutline,
            if (isBn) "আপডেট চেক ব্যর্থ" else "Update check failed",
            colors.fridayColor
        )
        UpdateManager.Phase.Installing -> Triple(
            Icons.Filled.SystemUpdateAlt,
            if (isBn) "ইনস্টল হচ্ছে…" else "Installing…",
            colors.primary
        )
        else -> Triple(
            Icons.Filled.SystemUpdateAlt,
            if (isBn) "আপডেট চেক করতে নিচের বাটনে চাপুন" else "Tap below to check for updates",
            colors.textSecondary
        )
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        if (state.phase == UpdateManager.Phase.Checking) {
            CircularProgressIndicator(Modifier.size(15.dp), strokeWidth = 2.dp, color = colors.primary)
        } else if (icon != null) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(17.dp))
        }
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = tint)
    }
}
