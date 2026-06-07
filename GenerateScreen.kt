package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import com.example.viewmodel.VoltViewModel

@Composable
fun GenerateScreen(viewModel: VoltViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    
    val titleInput by viewModel.titleInput.collectAsState()
    val urlInput by viewModel.urlInput.collectAsState()

    var activeBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var lastGeneratedUrl by remember { mutableStateOf("") }
    var lastGeneratedTitle by remember { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Tab Header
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
                    text = "صانع الباركود والرموز",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "اكتب الرابط وحدّد عنوان الحفظ لإنتاج الرمز الخاص بك",
                    color = Color(0xCCFFFFFF),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Configuration Workbox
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
                    text = "تكوين الباركود",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Title Input
                GlassTextField(
                    value = titleInput,
                    onValueChange = { viewModel.setTitleInput(it) },
                    label = "اسم الباركود / عنوان المرجع",
                    placeholder = "مثال: موقعي الشخصي",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Bookmark, contentDescription = null, tint = Color(0xFFFF1744))
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // URL Input
                GlassTextField(
                    value = urlInput,
                    onValueChange = { viewModel.setUrlInput(it) },
                    label = "الرابط المطلوب (موقع ويب)",
                    placeholder = "https://my-website.com",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = Color(0xFFFF1744))
                    }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Action Call Button
                Button(
                    onClick = {
                        if (urlInput.isBlank()) {
                            Toast.makeText(context, "الرجاء إدخال رابط الموقع أولاً", Toast.LENGTH_SHORT).show()
                        } else {
                            val bmp = QrGenerator.generateQrCode(urlInput)
                            if (bmp != null) {
                                activeBitmap = bmp
                                lastGeneratedUrl = urlInput
                                lastGeneratedTitle = if (titleInput.isNotBlank()) titleInput else "تلقائي"
                                
                                // Call viewModel save to update database
                                viewModel.saveBarcode(titleInput, urlInput)
                                
                                Toast.makeText(context, "تمت التوليد والحفظ!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "تعذر إنشاء الباركود", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF1744) // Red button accent
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "إنشاء وحفظ الباركود",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Generation Display Output Card
        if (activeBitmap != null) {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "الرمز النشط: $lastGeneratedTitle",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = lastGeneratedUrl,
                        color = Color(0x90FFFFFF),
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))

                    // QR Paper Wrapper
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = activeBitmap!!.asImageBitmap(),
                            contentDescription = "الرمز المولد",
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Social Share and Copy Quick Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Copy URL Button
                        Button(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(lastGeneratedUrl))
                                Toast.makeText(context, "تم نسخ الرابط!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x30FFFFFF)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نسخ الرابط", color = Color.White, fontSize = 12.sp)
                        }

                        // Share Intent Button
                        Button(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_SUBJECT, lastGeneratedTitle)
                                    putExtra(Intent.EXTRA_TEXT, "$lastGeneratedTitle\n$lastGeneratedUrl")
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "مشاركة الباركود")
                                context.startActivity(shareIntent)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF1744) // Red for action
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مشاركة", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
