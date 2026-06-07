package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.GlassCard
import com.example.viewmodel.VoltViewModel

@Composable
fun SettingsScreen(viewModel: VoltViewModel) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Read toggles from state
    val muteNotifications by viewModel.muteNotifications.collectAsState()
    val permNotifications by viewModel.permNotifications.collectAsState()
    val permPhotos by viewModel.permPhotos.collectAsState()
    val permLocation by viewModel.permLocation.collectAsState()
    val permOverlay by viewModel.permOverlay.collectAsState()
    val permMicrophone by viewModel.permMicrophone.collectAsState()
    val permCamera by viewModel.permCamera.collectAsState()

    // Activity Result Launchers for interactive Android Permissions!
    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val fineGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = results[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        if (!fineGranted && !coarseGranted) {
            Toast.makeText(context, "تم رفض إذن الموقع", Toast.LENGTH_SHORT).show()
            // Keep DB switch state synced - turn off if denied
            if (permLocation) viewModel.togglePermLocation()
        } else {
            Toast.makeText(context, "تم تفعيل إذن الموقع الجغرافي", Toast.LENGTH_SHORT).show()
        }
    }

    val microphoneLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "تم رفض إذن الميكروفون", Toast.LENGTH_SHORT).show()
            if (permMicrophone) viewModel.togglePermMicrophone()
        } else {
            Toast.makeText(context, "تم تفعيل إذن الميكروفون", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, "تم رفض إذن الكاميرا", Toast.LENGTH_SHORT).show()
            if (permCamera) viewModel.togglePermCamera()
        } else {
            Toast.makeText(context, "تم تفعيل إذن الكاميرات", Toast.LENGTH_SHORT).show()
        }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !granted) {
            Toast.makeText(context, "تم رفض إرسال الإشعارات", Toast.LENGTH_SHORT).show()
            if (permNotifications) viewModel.togglePermNotifications()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Tab Header Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "الإعدادات العامة والأذونات",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "تحكم في سلوك التطبيق وصلاحيات الأجهزة المحلية الخاصة بجهازك",
                    color = Color(0xCCFFFFFF),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Notification Settings Package
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "تكوين التنبيهات",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(10.dp))

                // Mute notifications toggle
                SettingsToggleRow(
                    icon = Icons.Default.NotificationsOff,
                    title = "كتم الإشعارات",
                    description = "إلغاء تفعيل كافة التنبيهات والأصوات داخل وخارج التطبيق",
                    checked = muteNotifications,
                    onCheckedChange = { viewModel.toggleMuteNotifications() }
                )
            }
        }

        // Standard System Device Permissions Package
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "صلاحيات وأذونات الأجهزة",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(10.dp))

                // 1. Notifications Permissions Toggle
                SettingsToggleRow(
                    icon = Icons.Default.Notifications,
                    title = "تفعيل الإشعارات والتنبيهات",
                    description = "السماح للتطبيق بإرسال مذكرات وتحديثات جديدة",
                    checked = permNotifications,
                    onCheckedChange = {
                        viewModel.togglePermNotifications()
                        if (!permNotifications && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )

                Divider(color = Color(0x15FFFFFF), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // 2. Photos and Videos Toggle
                SettingsToggleRow(
                    icon = Icons.Default.PhotoLibrary,
                    title = "تفعيل صور وفيديوهات",
                    description = "السماح بالوصول لمعرض الصور لحفظ الأكواد ومشاركتها",
                    checked = permPhotos,
                    onCheckedChange = { viewModel.togglePermPhotos() }
                )

                Divider(color = Color(0x15FFFFFF), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // 3. Location toggle
                SettingsToggleRow(
                    icon = Icons.Default.MyLocation,
                    title = "تفعيل الموقع الجغرافي",
                    description = "ربط موقعك الحالي لتصنيف الباركودات جغرافياً",
                    checked = permLocation,
                    onCheckedChange = {
                        viewModel.togglePermLocation()
                        if (!permLocation) {
                            locationLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )

                Divider(color = Color(0x15FFFFFF), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // 4. Draw over other apps toggle
                SettingsToggleRow(
                    icon = Icons.Default.Window,
                    title = "تفعيل وضع فوق التطبيقات الأخرى",
                    description = "تمكين فولت من إظهار أيقونة عائمة سريعة خارج التطبيق",
                    checked = permOverlay,
                    onCheckedChange = {
                        viewModel.togglePermOverlay()
                        if (!permOverlay && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            try {
                                val intent = Intent(
                                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                    Uri.parse("package:${context.packageName}")
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "الرجاء منح الإذن يدوياً من إعدادات النظام", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )

                Divider(color = Color(0x15FFFFFF), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // 5. Microphone toggle
                SettingsToggleRow(
                    icon = Icons.Default.Mic,
                    title = "تفعيل الميكروفون",
                    description = "السماح باستخدام الصوت للبحث والمسح بالأوامر الصوتية",
                    checked = permMicrophone,
                    onCheckedChange = {
                        viewModel.togglePermMicrophone()
                        if (!permMicrophone) {
                            microphoneLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    }
                )

                Divider(color = Color(0x15FFFFFF), thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))

                // 6. Camera toggle
                SettingsToggleRow(
                    icon = Icons.Default.Videocam,
                    title = "تفعيل الكاميرا الأمامية والخلفية",
                    description = "تشغيل البث اللاسلكي والعدسات لقراءة رموز الباركود",
                    checked = permCamera,
                    onCheckedChange = {
                        viewModel.togglePermCamera()
                        if (!permCamera) {
                            cameraLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Extra Reset Options
        Button(
            onClick = {
                Toast.makeText(context, "تم استعادة الإعدادات الافتراضية بنجاح", Toast.LENGTH_SHORT).show()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0x20FFFFFF)
            ),
            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("إعادة تعيين كافة الأذونات", color = Color.White)
        }
    }
}

@Composable
fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Red Icon representation on left side (or appropriate design)
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(Color(0x30FFFFFF), shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFFFF1744), // Vivid Red Icon Color
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Text labels inside settings
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                color = Color(0xBBFFFFFF),
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Right
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Switch controller
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFFFF1744), // Crimson/Red Track
                uncheckedThumbColor = Color(0xFFCCCCCC),
                uncheckedTrackColor = Color(0x20FFFFFF)
            )
        )
    }
}
