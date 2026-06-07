package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.utils.QrGenerator
import com.example.viewmodel.VoltViewModel
import com.google.common.util.concurrent.ListenableFuture
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import java.nio.ByteBuffer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraScreen(viewModel: VoltViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val isFrontCamera by viewModel.isFrontCamera.collectAsState()
    
    // UI Scanning States
    var scannedUrl by remember { mutableStateOf<String?>(null) }
    var scannedQrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isScanningActive by remember { mutableStateOf(true) }
    
    // Simulated Input state for emulator demo
    var showSimulatedInputDialog by remember { mutableStateOf(false) }
    var simulatedUrlText by remember { mutableStateOf("") }
    
    // Save to Database State inside dialog
    var itemTitleForSave by remember { mutableStateOf("") }

    // Check camera permission
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            Toast.makeText(context, "تم تفعيل الكاميرا بنجاح", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "الكاميرا تتطلب إذناً للعمل", Toast.LENGTH_SHORT).show()
        }
    }

    // Capture Scan Callback
    val onLinkDetected: (String) -> Unit = { rawLink ->
        if (isScanningActive && rawLink.isNotBlank()) {
            isScanningActive = false
            scannedUrl = rawLink
            itemTitleForSave = "" // reset
            
            // Auto generate QR code on the spot!
            val bmp = QrGenerator.generateQrCode(rawLink, 400)
            scannedQrBitmap = bmp
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Tab Title Card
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
                    text = "قارئ الباركود الذكي",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "وجه الكاميرا لروابط المواقع والـ QR Code لتحويلها فوراً",
                    color = Color(0xCCFFFFFF),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Camera Feed Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                if (isScanningActive) {
                    // Real Live Camera with interactive analyzer
                    CameraPreviewView(
                        isFront = isFrontCamera,
                        onQrScanned = onLinkDetected
                    )
                    // Overlay scanner laser
                    ScannerOverlay()
                } else {
                    // Scanner paused while displaying dialog
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xE01C1C1E)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "تم المسح",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("تم التقاط الرمز بنجاح", color = Color.White, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { isScanningActive = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744))
                            ) {
                                Text("إعادة تفعيل المسح", color = Color.White)
                            }
                        }
                    }
                }
            } else {
                // Permission Request Card
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "طلب اذن الكاميرا",
                        tint = Color(0xFFFF1744),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "يتطلب المسح الذكي استخدام كاميرا الهاتف",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF1744)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("تفعيل إذن الكاميرا", color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions
        GlassCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Switch Camera Lens Button
                Button(
                    onClick = { viewModel.toggleCameraLens() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0x30FFFFFF)
                    ),
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "كاميرا",
                        tint = Color(0xFFFF1744),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFrontCamera) "السيلفي" else "الكاميرا الخلفية",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }

                // Simulated Tap Scan input popup
                Button(
                    onClick = { showSimulatedInputDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF1744)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.TapAndPlay, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("مسح تجريبي للرابط", color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }

    // --- Interactive Simulation Dialog (Paste/Type URL for immediate QR code output) ---
    if (showSimulatedInputDialog) {
        Dialog(onDismissRequest = { showSimulatedInputDialog = false }) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "محاكاة مسح باركود (رابط)",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    GlassTextField(
                        value = simulatedUrlText,
                        onValueChange = { simulatedUrlText = it },
                        label = "أدخل رابط الموقع لمحاكات الكاميرا",
                        placeholder = "https://www.google.com",
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = Color(0xFFFF1744))
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showSimulatedInputDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0x20FFFFFF)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("إلغاء", color = Color.White)
                        }
                        
                        Button(
                            onClick = {
                                if (simulatedUrlText.isBlank()) {
                                    Toast.makeText(context, "الرجاء إدخال الرواية مسح", Toast.LENGTH_SHORT).show()
                                } else {
                                    showSimulatedInputDialog = false
                                    onLinkDetected(simulatedUrlText)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("مسح الآن", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // --- scannedQrBitmap display overlay dialog ---
    if (scannedUrl != null && scannedQrBitmap != null) {
        Dialog(onDismissRequest = {
            scannedUrl = null
            scannedQrBitmap = null
            isScanningActive = true
        }) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎉 تم كشف وتحويل الرابط بنجاح 🎉",
                        color = Color(0xFFFFD600),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Text(
                        text = scannedUrl ?: "",
                        color = Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0x30000000), shape = RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Display the dynamic generated QR Code instantly!
                    Box(
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = scannedQrBitmap!!.asImageBitmap(),
                            contentDescription = "الرمز المولد للرابط",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Save Field to Save directly to local SQLite databases!
                    GlassTextField(
                        value = itemTitleForSave,
                        onValueChange = { itemTitleForSave = it },
                        label = "اسم لمرجع الرابط لحفظه (اختياري)",
                        placeholder = "مثال: موقع فولت",
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = null, tint = Color(0xFFFF1744))
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Button row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Copy URL tool
                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(scannedUrl ?: ""))
                                Toast.makeText(context, "تم نسخ الرابط!", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier
                                .background(Color(0x20FFFFFF), shape = RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "نسخ", tint = Color.White)
                        }

                        // Share URL tool
                        IconButton(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, scannedUrl)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "مشاركة الرابط الكاشف"))
                            },
                            modifier = Modifier
                                .background(Color(0x20FFFFFF), shape = RoundedCornerShape(12.dp))
                                .size(48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = Color.White)
                        }

                        // Save Button
                        Button(
                            onClick = {
                                val finalTitle = if (itemTitleForSave.isNotBlank()) itemTitleForSave else "مسح عائم"
                                viewModel.saveBarcode(finalTitle, scannedUrl ?: "")
                                Toast.makeText(context, "تم حفظ الرمز في التاريخ!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("حفظ", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Close/Next
                    Button(
                        onClick = {
                            scannedUrl = null
                            scannedQrBitmap = null
                            isScanningActive = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("إغلاق والعودة للمسح", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun CameraPreviewView(
    isFront: Boolean,
    onQrScanned: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // Handle fallbacks in emulators/environments without real cameras
    var loadError by remember { mutableStateOf(false) }

    if (!loadError) {
        val previewView = remember {
            PreviewView(context).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        }

        DisposableEffect(isFront, lifecycleOwner) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            var cameraProvider: ProcessCameraProvider? = null
            
            cameraProviderFuture.addListener({
                try {
                    cameraProvider = cameraProviderFuture.get()
                    val cameraSelector = CameraSelector.Builder()
                        .requireLensFacing(if (isFront) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK)
                        .build()

                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                    // Setup ZXing Image Analyzer
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    var lastAnalyzedTime = 0L

                    imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { imageProxy ->
                        val currentTime = System.currentTimeMillis()
                        // Throttle analysis to once every 1000mS
                        if (currentTime - lastAnalyzedTime >= 1000) {
                            lastAnalyzedTime = currentTime
                            val buffer = imageProxy.planes[0].buffer
                            val data = ByteArray(buffer.remaining())
                            buffer.get(data)
                            
                            val source = PlanarYUVLuminanceSource(
                                data,
                                imageProxy.width,
                                imageProxy.height,
                                0,
                                0,
                                imageProxy.width,
                                imageProxy.height,
                                false
                            )
                            val bBitmap = BinaryBitmap(HybridBinarizer(source))
                            try {
                                val reader = MultiFormatReader()
                                val result = reader.decode(bBitmap)
                                val text = result.text ?: ""
                                if (text.isNotBlank()) {
                                    onQrScanned(text)
                                }
                            } catch (e: Exception) {
                                // No barcode found in this frame
                            }
                        }
                        imageProxy.close()
                    }

                    cameraProvider?.unbindAll()
                    cameraProvider?.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                    loadError = true
                }
            }, ContextCompat.getMainExecutor(context))

            onDispose {
                try {
                    cameraProvider?.unbindAll()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { previewView }
        )
    } else {
        CameraSimulatorFallback(isFront = isFront)
    }
}

@Composable
fun CameraSimulatorFallback(isFront: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1C1C1E)),
        contentAlignment = Alignment.Center
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "sim_transition")
        val gridPulse by infiniteTransition.animateFloat(
            initialValue = 0.3f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isFront) Icons.Default.CameraFront else Icons.Default.CameraRear,
                contentDescription = "محاكاة كاميرا",
                tint = Color(0xFFFF1744).copy(alpha = gridPulse),
                modifier = Modifier.size(64.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "جاري البث الافتراضي: " + if (isFront) "الكاميرا الأمامية" else "الكاميرا الخلفية",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "[بيئة تجريبية نشطة]",
                color = Color(0x80FFFFFF),
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun ScannerOverlay() {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_laser")
    val laserYPercentage by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_y"
    )

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val boxSize = width.coerceAtMost(height) * 0.65f
            
            val left = (width - boxSize) / 2
            val top = (height - boxSize) / 2
            val right = left + boxSize
            val bottom = top + boxSize

            val shadowColor = Color(0x60000000)
            drawRect(color = shadowColor, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(width, top))
            drawRect(color = shadowColor, topLeft = Offset(0f, bottom), size = androidx.compose.ui.geometry.Size(width, height - bottom))
            drawRect(color = shadowColor, topLeft = Offset(0f, top), size = androidx.compose.ui.geometry.Size(left, boxSize))
            drawRect(color = shadowColor, topLeft = Offset(right, top), size = androidx.compose.ui.geometry.Size(width - right, boxSize))

            val cornerLength = 40f
            val strokeWidth = 8f
            val redColor = Color(0xFFFF1744)

            drawLine(color = redColor, start = Offset(left, top), end = Offset(left + cornerLength, top), strokeWidth = strokeWidth)
            drawLine(color = redColor, start = Offset(left, top), end = Offset(left, top + cornerLength), strokeWidth = strokeWidth)

            drawLine(color = redColor, start = Offset(right, top), end = Offset(right - cornerLength, top), strokeWidth = strokeWidth)
            drawLine(color = redColor, start = Offset(right, top), end = Offset(right, top + cornerLength), strokeWidth = strokeWidth)

            drawLine(color = redColor, start = Offset(left, bottom), end = Offset(left + cornerLength, bottom), strokeWidth = strokeWidth)
            drawLine(color = redColor, start = Offset(left, bottom), end = Offset(left, bottom - cornerLength), strokeWidth = strokeWidth)

            drawLine(color = redColor, start = Offset(right, bottom), end = Offset(right - cornerLength, bottom), strokeWidth = strokeWidth)
            drawLine(color = redColor, start = Offset(right, bottom), end = Offset(right, bottom - cornerLength), strokeWidth = strokeWidth)

            val laserY = top + (boxSize * laserYPercentage)
            drawLine(
                color = redColor,
                start = Offset(left + 15f, laserY),
                end = Offset(right - 15f, laserY),
                strokeWidth = 6f
            )
        }
    }
}
