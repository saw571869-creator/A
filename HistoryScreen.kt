package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.database.BarcodeEntity
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.utils.QrGenerator
import com.example.viewmodel.VoltViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(viewModel: VoltViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val barcodes by viewModel.barcodes.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var selectedBarcode by remember { mutableStateOf<BarcodeEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                    text = "سجلات الرموز المنشأة",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "الأرشيف المحلي لجميع الرموز والروابط التي تم إنتاجها",
                    color = Color(0xCCFFFFFF),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Inline Search in History Screen itself
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    label = "ابحث بالاسم أو رابط الموقع...",
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "بحث", tint = Color(0xFFFF1744))
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "مسح", tint = Color.White)
                            }
                        }
                    } else null
                )
            }
        }

        // List elements
        if (barcodes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                GlassCard {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCode,
                            contentDescription = "السجلات فارغة",
                            tint = Color(0xFFFF1744),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isEmpty()) "لم يتم إنشاء أي كود بعد!" else "لا توجد نتائج مطابقة لبحثك",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (searchQuery.isEmpty()) "توجه إلى الصفحة الرئيسية أو معالج الباركود لصناعة رمزك الأول" else "حاول كتابة أحرف بديلة للبحث",
                            color = Color(0x99FFFFFF),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(barcodes, key = { it.id }) { item ->
                    BarcodeItemRow(
                        entity = item,
                        onItemClick = { selectedBarcode = item },
                        onFavoriteClick = { viewModel.toggleFavorite(item) },
                        onDeleteClick = { viewModel.deleteBarcode(item) },
                        onCopyClick = {
                            clipboardManager.setText(AnnotatedString(item.url))
                            Toast.makeText(context, "تم نسخ الرابط الحافظة", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Modal QR Code Display Dialog
    selectedBarcode?.let { barcode ->
        val qrBitmap = remember(barcode.url) { QrGenerator.generateQrCode(barcode.url, 512) }
        
        Dialog(onDismissRequest = { selectedBarcode = null }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
                    .border(2.dp, Color(0x33FFFFFF), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFA050505) // Black glass dialog backdrop
                )
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Title
                    Text(
                        text = barcode.title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = barcode.url,
                        color = Color(0x80FFFFFF),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // QR Display Paper Card
                    Box(
                        modifier = Modifier
                            .size(240.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = barcode.title,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("فشل توليد الرمز", color = Color.Red)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action buttons in modal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Share URL Action
                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, barcode.title)
                                    putExtra(Intent.EXTRA_TEXT, "${barcode.title}\n${barcode.url}")
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة الرابط"))
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF1744) // Red icon background
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("مشاركة", color = Color.White, fontSize = 12.sp)
                        }

                        // Close Dialog Button
                        Button(
                            onClick = { selectedBarcode = null },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0x30FFFFFF)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إغلاق", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.fillCarverWidthMax(maxWidth: androidx.compose.ui.unit.Dp): Modifier = this.widthIn(max = maxWidth)

@Composable
fun BarcodeItemRow(
    entity: BarcodeEntity,
    onItemClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onCopyClick: () -> Unit
) {
    val dateString = remember(entity.timestamp) {
        val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
        sdf.format(Date(entity.timestamp))
    }

    GlassCard(
        onClick = onItemClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // QR Code icon representing generated preview
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x30FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = null,
                    tint = Color(0xFFFF1744), // Vivid Red
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Body info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = entity.title,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    if (entity.isFavorite) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "مفضل",
                            tint = Color(0xFFFFD700), // Pure Gold star icon
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(2.dp))
                
                Text(
                    text = entity.url,
                    color = Color(0xBBFFFFFF),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dateString,
                    color = Color(0x60FFFFFF),
                    fontSize = 10.sp
                )
            }

            // Quick Operations Toolbar
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Copy
                IconButton(onClick = onCopyClick) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "نسخ",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Favorite
                IconButton(onClick = onFavoriteClick) {
                    Icon(
                        imageVector = if (entity.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "تفضيل",
                        tint = if (entity.isFavorite) Color(0xFFFFD700) else Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Delete
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "حذف",
                        tint = Color(0xFFFF1744), // Red for delete action
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
