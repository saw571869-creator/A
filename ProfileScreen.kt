package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.viewmodel.VoltViewModel

@Composable
fun ProfileScreen(viewModel: VoltViewModel) {
    val context = LocalContext.current
    val barcodes by viewModel.barcodes.collectAsState()
    val scrollState = rememberScrollState()

    // Counts for active stats
    val favoritesCount = remember(barcodes) { barcodes.count { it.isFavorite } }
    
    // Check which permissions are toggled
    val permCamera by viewModel.permCamera.collectAsState()
    val permMicrophone by viewModel.permMicrophone.collectAsState()
    val permLocation by viewModel.permLocation.collectAsState()
    val permPhotos by viewModel.permPhotos.collectAsState()
    val permNotifications by viewModel.permNotifications.collectAsState()

    val activePermissionsCount = remember(permCamera, permMicrophone, permLocation, permPhotos, permNotifications) {
        var count = 0
        if (permCamera) count++
        if (permMicrophone) count++
        if (permLocation) count++
        if (permPhotos) count++
        if (permNotifications) count++
        count
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Upper Profile details card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Profile Avatar simulation with glass effect
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0x30FFFFFF))
                        .border(2.dp, Color(0xFFFF1744), CircleShape), // Glowing Red Border
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "الملف الشخصي",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // User details
                Text(
                    text = "الحساب الشخصي لفولت",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                // The requested user email addresses
                Text(
                    text = "volt.drinks10@gmail.com",
                    color = Color(0xBBFFFFFF),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Role chip
                Box(
                    modifier = Modifier
                        .background(Color(0x20FFFF17), RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0xFFFF1744).copy(0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "عضو مميّز (VIP)",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Numerical Metrics Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "معلومات الكود والأمن",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // QR codes
                    MetricBox(
                        title = "الرموز الحالية",
                        value = "${barcodes.size}",
                        icon = Icons.Default.QrCode
                    )

                    // Favorites
                    MetricBox(
                        title = "الرموز المفضلة",
                        value = "$favoritesCount",
                        icon = Icons.Default.Star
                    )

                    // Active Permissions
                    MetricBox(
                        title = "الأذونات المفعلة",
                        value = "$activePermissionsCount / 5",
                        icon = Icons.Default.Security
                    )
                }
            }
        }

        // Share app portfolio action card
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "مشاركة لوحة فولت ومبادئ العمل",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "شارك تطبيق فولت مع الأصدقاء والزملاء والجهات لتسهيل إنشاء وركن رموز QR codes محلياً.",
                    color = Color(0x99FFFFFF),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "تطبيق فولت للرموز")
                            putExtra(Intent.EXTRA_TEXT, "تطبيق فولت الذكي لإنشاء رموز QR Code بروابط المواقع ⚡ - قم بتحميله وحفظ سجلاتك محلياً وبلون أورنج رائع!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "مشاركة تطبيق فولت"))
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF1744) // Red action background
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("انشر التطبيق الآن", color = Color.White)
                }
            }
        }
    }
}

@Composable
fun MetricBox(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.width(90.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFFFF1744), // Crimson Red
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            color = Color(0x80FFFFFF),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
