package com.example.baenhi.presentation.misc

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.data.database.AppDatabase
import com.example.baenhi.data.database.TasbihStateEntity
import com.example.baenhi.data.datastore.LocalUserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.presentation.common.ModalHeader
import com.example.baenhi.presentation.common.BottomSheetDialog
import com.example.baenhi.presentation.common.ModalIconButton

@Composable
fun DigitalTasbihDialog(
    onDismissRequest: () -> Unit
) {
    val colors = rememberAppColors()
    val primaryColor = colors.primary
    val context = LocalContext.current
    val userSettings = LocalUserSettings.current
    val isBn = userSettings.appLanguage != "en"

    var currentCount by remember { mutableIntStateOf(0) }
    var totalCount by remember { mutableIntStateOf(0) }
    var lapCount by remember { mutableIntStateOf(0) }

    val zikrPresets = listOf(
        Triple("سُبْحَانَ اللَّهِ", if (isBn) "সুবহানাল্লাহ (৩৩ বার)" else "SubhanAllah (33 times)", 33),
        Triple("الْحَمْدُ لِلَّهِ", if (isBn) "আলহামদুলিল্লাহ (৩৩ বার)" else "Alhamdulillah (33 times)", 33),
        Triple("اللَّهُ أَكْبَرُ", if (isBn) "আল্লাহু আকবার (৩৪ বার)" else "Allahu Akbar (34 times)", 34),
        Triple("لَا إِلٰهَ إِلَّا اللّٰهُ", if (isBn) "লা ইলাহা ইল্লাল্লাহ (১০০ বার)" else "La ilaha illallah (100 times)", 100),
        Triple("أَسْتَغْفِرُ اللَّهَ", if (isBn) "আস্তাগফিরুল্লাহ (১০০ বার)" else "Astaghfirullah (100 times)", 100),
        Triple("اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", if (isBn) "দরূদ শরীফ (১০০ বার)" else "Salawat / Durood (100 times)", 100)
    )

    var selectedPresetIndex by remember { mutableIntStateOf(0) }
    var stateLoaded by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // SQLite (Room), totally offline: restore count/laps/total/preset on
    // open, save on every change so closing the modal loses nothing.
    LaunchedEffect(Unit) {
        val saved = withContext(Dispatchers.IO) {
            AppDatabase.getInstance(context).tasbihDao().getState()
        }
        if (saved != null) {
            currentCount = saved.currentCount
            totalCount = saved.totalCount
            lapCount = saved.lapCount
            selectedPresetIndex = saved.presetIndex.coerceIn(0, 5)
        }
        stateLoaded = true
    }
    LaunchedEffect(currentCount, totalCount, lapCount, selectedPresetIndex, stateLoaded) {
        if (!stateLoaded) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            AppDatabase.getInstance(context).tasbihDao().saveState(
                TasbihStateEntity(
                    currentCount = currentCount,
                    totalCount = totalCount,
                    lapCount = lapCount,
                    presetIndex = selectedPresetIndex
                )
            )
        }
    }
    val currentPreset = zikrPresets[selectedPresetIndex]
    val target = currentPreset.third

    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f),
        label = "tasbihScale"
    )

    fun vibrate() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vibratorManager?.defaultVibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(35, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(35)
                }
            }
        } catch (_: Exception) {}
    }

    BottomSheetDialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        // No extra ModalBackHandler: BottomSheetDialog's own BackHandler
        // (dismissOnBackPress defaults true) closes topmost with animation;
        // a second handler registered here would pre-empt it (LIFO) and
        // dismiss instantly without the exit animation.
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.screenBg)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .testTag("tasbih_dialog_container"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ModalHeader(
                    title = if (isBn) "ডিজিটাল তাসবিহ" else "Digital Tasbih",
                    onDismiss = onDismissRequest,
                    headerActions = {
                        ModalIconButton(
                            icon = Icons.Default.Refresh,
                            contentDescription = if (isBn) "সব রিসেট" else "Reset All",
                            onClick = {
                                currentCount = 0
                                totalCount = 0
                                lapCount = 0
                            },
                            modifier = Modifier.testTag("btn_reset_all_tasbih")
                        )
                    }
                )

                // Zikr Selector Pills
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentPreset.first,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Text(
                        text = currentPreset.second,
                        fontSize = 15.sp,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Preset Quick Tabs
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        zikrPresets.forEachIndexed { index, item ->
                            val isSelected = selectedPresetIndex == index
                            Surface(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedPresetIndex = index
                                        currentCount = 0
                                    },
                                color = if (isSelected) primaryColor else colors.accentPale
                            ) {
                                val label = if (isBn) item.third.toString().toBnDigits() + " বার" else "${item.third}x"
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) colors.onPrimary else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp)
                                )
                            }
                        }
                    }
                }

                // Digital Counter Display & Target Progress
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(vertical = 10.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colors.headerBg
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isBn) "চক্র (Laps)" else "Laps", fontSize = 12.sp, color = colors.textSecondary)
                                val lapStr = if (isBn) lapCount.toString().toBnDigits() else lapCount.toString()
                                Text(lapStr, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isBn) "লক্ষ্যমাত্রা" else "Target", fontSize = 12.sp, color = colors.textSecondary)
                                val targetStr = if (isBn) target.toString().toBnDigits() else target.toString()
                                Text(targetStr, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = primaryColor)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (isBn) "মোট গণনা" else "Total", fontSize = 12.sp, color = colors.textSecondary)
                                val totalStr = if (isBn) totalCount.toString().toBnDigits() else totalCount.toString()
                                Text(totalStr, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Large Digital Number
                        val currentStr = if (isBn) currentCount.toString().toBnDigits() else currentCount.toString()
                        Text(
                            text = currentStr,
                            fontSize = 68.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Linear Progress Indicator
                        val progress = if (target > 0) (currentCount.toFloat() / target).coerceIn(0f, 1f) else 0f
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = primaryColor,
                            trackColor = colors.divider
                        )
                    }
                }

                // Tap Button & Reset Button
                Column(
                    modifier = Modifier.padding(bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Big Interactive Round Bead Tap Button
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .scale(scale)
                            .clip(CircleShape)
                            .background(primaryColor)
                            .border(6.dp, colors.primaryPillBg, CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                vibrate()
                                currentCount++
                                totalCount++
                                if (currentCount >= target) {
                                    lapCount++
                                    currentCount = 0
                                }
                            }
                            .testTag("btn_tasbih_tap"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isBn) "ট্যাপ করুন" else "TAP",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "COUNT",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.onPrimary.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Mini reset current count button
                    OutlinedButton(
                        onClick = { currentCount = 0 },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.textSecondary)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isBn) "বর্তমান কাউন্ট ০ করুন" else "Reset current count", fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
