package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.utils.QrGenerator
import com.example.viewmodel.VoltScreen
import com.example.viewmodel.VoltViewModel

@Composable
fun HomeScreen(viewModel: VoltViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val barcodes by viewModel.barcodes.collectAsState()
    
    var localTitle by remember { mutableStateOf("") }
    var localUrl by remember { mutableStateOf("") }
    var generatedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Welcome and Intro header card (Black Glass)
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "فولت شعار",
                    tint = Color(0xFFFF1744), // Red Volt
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "مرحباً بك في تطبيق فولت لإنشاء الباركود",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "حوّل أي رابط موقع إلى رمز للتشغيل والاستجابة السريعة فورياً، محلياً وبشكل آمن تماماً.",
                    color = Color(0xCCFFFFFF),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Stats summary row in dual cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("إجمالي الباركود", color = Color(0xBBFFFFFF), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${barcodes.size}",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            GlassCard(
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("المفضلة", color = Color(0xBBFFFFFF), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${barcodes.count { it.isFavorite }}",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Fast Quick QR Generator Canvas Pane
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
                    text = "إنشاء باركود سريع",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(12.dp))

                GlassTextField(
                    value = localTitle,
                    onValueChange = { localTitle = it },
                    label = "اسم العنوان (مثال: جوجل)",
                    placeholder = "أدخل اسم توضيحي للكود",
                    leadingIcon = {
                        Icon(Icons.Default.Label, contentDescription = null, tint = Color(0xFFFF1744))
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                GlassTextField(
                    value = localUrl,
                    onValueChange = { localUrl = it },
                    label = "رابط الموقع الإلكتروني (URL)",
                    placeholder = "https://example.com",
                    leadingIcon = {
                        Icon(Icons.Default.Link, contentDescription = null, tint = Color(0xFFFF1744))
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Generate button
                    Button(
                        onClick = {
                            if (localUrl.isBlank()) {
                                Toast.makeText(context, "الرجاء إدخال رابط الموقع أولاً", Toast.LENGTH_SHORT).show()
                            } else {
                                val bitmap = QrGenerator.generateQrCode(localUrl)
                                if (bitmap != null) {
                                    generatedBitmap = bitmap
                                    // Automatically save into database as well
                                    viewModel.saveBarcode(localTitle, localUrl)
                                    Toast.makeText(context, "تمت التوليد والحفظ في السجلات", Toast.LENGTH_SHORT).show()
                                    localTitle = ""
                                    localUrl = ""
                                } else {
                                    Toast.makeText(context, "فشل توليد الكود", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF1744) // Vibrant Red Background
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("توليد QR", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    if (generatedBitmap != null) {
                        Button(
                            onClick = {
                                generatedBitmap = null
                                Toast.makeText(context, "تم مسح الشاشة", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x30FFFFFF)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("مسح", color = Color.White)
                        }
                    }
                }

                // If QR code generated, display beautifully!
                generatedBitmap?.let { bitmap ->
                    Spacer(modifier = Modifier.height(20.dp))
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "الرمز الذي تم إنشاؤه",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "تم التوليد بنجاح! تم حفظ الكود تلقائياً في السجلات.",
                        color = Color(0xFF4CAF50),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Fast Shortcuts Grid
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "وصول سريع باللمس",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Shortcut 1
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(VoltScreen.HISTORY) },
                            modifier = Modifier
                                .background(Color(0x30FFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0x15FFFFFF), shape = RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Default.History, contentDescription = "سجلات", tint = Color(0xFFFF1744))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("السجلات", color = Color.White, fontSize = 11.sp)
                    }

                    // Shortcut 2
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(VoltScreen.CAMERA) },
                            modifier = Modifier
                                .background(Color(0x30FFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0x15FFFFFF), shape = RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "كاميرا", tint = Color(0xFFFF1744))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("الكود والكاميرا", color = Color.White, fontSize = 11.sp)
                    }

                    // Shortcut 3
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(VoltScreen.SETTINGS) },
                            modifier = Modifier
                                .background(Color(0x30FFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0x15FFFFFF), shape = RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = Color(0xFFFF1744))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("الإعدادات", color = Color.White, fontSize = 11.sp)
                    }

                    // Shortcut 4
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = { viewModel.navigateTo(VoltScreen.PROFILE) },
                            modifier = Modifier
                                .background(Color(0x30FFFFFF), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0x15FFFFFF), shape = RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "ملف شخصي", tint = Color(0xFFFF1744))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("الحساب", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
