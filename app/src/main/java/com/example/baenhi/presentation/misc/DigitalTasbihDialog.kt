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
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.baenhi.data.datastore.LocalUserSettings
import com.example.baenhi.domain.calendar.BangladeshSunTithiCalculator.toBnDigits
import com.example.baenhi.ui.theme.rememberAppColors
import com.example.baenhi.ui.theme.Palette

@Composable
fun DigitalTasbihDialog(
    onDismissRequest: () -> Unit
) {
    val colors = rememberAppColors()
    val greenColor = colors.green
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

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.screenBg)
                .statusBarsPadding()
                .padding(16.dp),
            color = colors.screenBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tasbih_dialog_container"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.testTag("btn_close_tasbih")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = colors.textPrimary
                        )
                    }

                    Text(
                        text = if (isBn) "ডিজিটাল তাসবিহ" else "Digital Tasbih",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor
                    )

                    IconButton(
                        onClick = {
                            currentCount = 0
                            totalCount = 0
                            lapCount = 0
                        },
                        modifier = Modifier.testTag("btn_reset_all_tasbih")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset All",
                            tint = colors.fridayColor
                        )
                    }
                }

                // Zikr Selector Pills
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentPreset.first,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = greenColor,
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        zikrPresets.take(3).forEachIndexed { index, item ->
                            val isSelected = selectedPresetIndex == index
                            Surface(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedPresetIndex = index
                                        currentCount = 0
                                    },
                                color = if (isSelected) greenColor else if (colors.isDark) Color(0xFF2C2C2C) else Color(0xFFE8ECEF)
                            ) {
                                val label = if (isBn) item.third.toString().toBnDigits() + " বার" else "${item.third}x"
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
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
                        containerColor = if (colors.isDark) Color(0xFF1E1E1E) else Palette.Slate100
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
                                Text(targetStr, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = greenColor)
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
                            color = greenColor,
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
                            color = greenColor,
                            trackColor = if (colors.isDark) Color(0xFF333333) else Color(0xFFDDE3EA)
                        )
                    }
                }

                // Tap Button & Reset Button
                Column(
                    modifier = Modifier.padding(bottom = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Big Interactive Round Bead Tap Button
                    Box(
                        modifier = Modifier
                            .size(175.dp)
                            .scale(scale)
                            .clip(CircleShape)
                            .background(greenColor)
                            .border(6.dp, colors.greenPillBg, CircleShape)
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
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "COUNT",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Mini reset current count button
                    OutlinedButton(
                        onClick = { currentCount = 0 },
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
