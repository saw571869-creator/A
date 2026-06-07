package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.VoltScreen
import com.example.viewmodel.VoltViewModel

/**
 * Top App Bar with search toggles and BRAND launcher actions for WhatsApp, TikTok, Instagram
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoltTopBar(
    viewModel: VoltViewModel,
    onMenuClick: () -> Unit
) {
    val isSearchActive by viewModel.isSearchActive.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Glassmorphic top bar container
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(16.dp))
            .background(Color(0xBB000000), RoundedCornerShape(16.dp)) // Translucent black
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        if (isSearchActive) {
            // Search text field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("بحث عن باركود في السجلات...", color = Color(0x60FFFFFF), fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = Color(0xFFFF1744),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    singleLine = true
                )
                IconButton(onClick = { viewModel.toggleSearchActive() }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "إغلاق",
                        tint = Color(0xFFFF1744)
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left side: Drawer trigger
                IconButton(onClick = onMenuClick) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "القائمة الجانبية",
                        tint = Color(0xFFFF1744) // Red menu toggle
                    )
                }

                // Center: Name BOLD [فولت]
                Text(
                    text = "فولت",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )

                // Right deeds: Search and Social actions
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Search toggle button
                    IconButton(onClick = { 
                        viewModel.toggleSearchActive()
                        // Automatically direct to history search
                        viewModel.navigateTo(VoltScreen.HISTORY)
                    }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "بحث جاري",
                            tint = Color(0xFFFF1744)
                        )
                    }

                    // Instagram Button
                    IconButton(onClick = { viewModel.launchSocial("instagram") }) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera, // stylized representation
                            contentDescription = "Instagram",
                            tint = Color(0xFFFF1744)
                        )
                    }

                    // TikTok Button
                    IconButton(onClick = { viewModel.launchSocial("tiktok") }) {
                        Icon(
                            imageVector = Icons.Default.MusicNote, // stylized representation 
                            contentDescription = "TikTok",
                            tint = Color(0xFFFF1744)
                        )
                    }

                    // WhatsApp Button
                    IconButton(onClick = { viewModel.launchSocial("whatsapp") }) {
                        Icon(
                            imageVector = Icons.Default.Message, // stylized representation
                            contentDescription = "WhatsApp",
                            tint = Color(0xFFFF1744)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bottom Navigation layout styled as a floating glassmorphic pill bar under system view overlaps
 */
@Composable
fun VoltBottomBar(viewModel: VoltViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    val navBarItems = listOf(
        NavBarItem(VoltScreen.PROFILE, Icons.Default.Person, "حسابي"),
        NavBarItem(VoltScreen.CAMERA, Icons.Default.Videocam, "الكاميرا"),
        NavBarItem(VoltScreen.HISTORY, Icons.Default.History, "سجلات"),
        NavBarItem(VoltScreen.HOME, Icons.Default.Home, "الرئيسية")
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding() // Proper keyboard/system notch safe guards
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(24.dp))
                .background(Color(0xEE090909), RoundedCornerShape(24.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navBarItems.forEach { item ->
                val isActive = currentScreen == item.screen
                val iconTint = if (isActive) Color(0xFFFF1744) else Color(0x80FFFFFF)
                val bgAlpha = if (isActive) 0.15f else 0.0f
                
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFF1744).copy(alpha = bgAlpha))
                        .clickable { viewModel.navigateTo(item.screen) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.label,
                        color = if (isActive) Color.White else Color(0x60FFFFFF),
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

/**
 * Drawer navigation drawer contents
 */
@Composable
fun VoltDrawerContent(
    viewModel: VoltViewModel,
    onCloseDrawer: () -> Unit
) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    val drawerItems = listOf(
        DrawerItem(VoltScreen.HOME, Icons.Default.Home, "الصفحة الرئيسية"),
        DrawerItem(VoltScreen.HISTORY, Icons.Default.History, "سجلات الباركود"),
        DrawerItem(VoltScreen.GENERATE, Icons.Default.AddBox, "إنشاء باركود جديد"),
        DrawerItem(VoltScreen.SETTINGS, Icons.Default.Settings, "الإعدادات")
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(Color(0xFA090909)) // Dark solid translucent
            .border(1.dp, Color(0x15FFFFFF))
            .padding(20.dp)
            .statusBarsPadding()
    ) {
        // Drawer Header with Volt icon
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF1744).copy(alpha = 0.2f))
                    .border(1.5.dp, Color(0xFFFF1744), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = null,
                    tint = Color(0xFFFF1744), // Red logo
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "فولت باركود",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "إصدار v1.0",
                color = Color(0x50FFFFFF),
                fontSize = 10.sp
            )
        }

        Divider(color = Color(0x15FFFFFF), thickness = 1.dp, modifier = Modifier.padding(bottom = 20.dp))

        // Navigation elements
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            drawerItems.forEach { item ->
                val isActive = currentScreen == item.screen
                val cardColor = if (isActive) Color(0xFFFF1744).copy(0.12f) else Color.Transparent
                val borderLine = if (isActive) BorderStroke(1.dp, Color(0xFFFF1744).copy(alpha = 0.5f)) else null
                val textStyle = if (isActive) FontWeight.Bold else FontWeight.Medium
                val iconTint = if (isActive) Color(0xFFFF1744) else Color(0xAAFFFFFF)

                Surface(
                    onClick = {
                        viewModel.navigateTo(item.screen)
                        onCloseDrawer()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    color = cardColor,
                    shape = RoundedCornerShape(12.dp),
                    border = borderLine
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = item.label,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = textStyle
                            )
                        }
                        
                        if (isActive) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(Color(0xFFFF1744), CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Footer brand sign
        Text(
            text = "تطوير تطبيق فولت الفاخر ⚡",
            color = Color(0x30FFFFFF),
            fontSize = 10.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

data class NavBarItem(
    val screen: VoltScreen,
    val icon: ImageVector,
    val label: String
)

data class DrawerItem(
    val screen: VoltScreen,
    val icon: ImageVector,
    val label: String
)
