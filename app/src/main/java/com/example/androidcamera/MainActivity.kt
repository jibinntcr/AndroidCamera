package com.example.androidcamera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.androidcamera.ui.theme.AndroidCameraTheme

// BITS Pilani Institutional Colors
val BITS_Yellow = Color(0xFFFFD700) // Engineering
val BITS_Blue = Color(0xFF003366)   // Science
val BITS_Red = Color(0xFFB22222)    // Humanities

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidCameraTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    // --- HEADER SECTION ---
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text("CS 15 | SDPD CAMERA", color = Color.White, fontWeight = FontWeight.Bold)
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = BITS_Blue)
                        )
                    },
                    // --- FOOTER SECTION ---
                    bottomBar = {
                        BottomAppBar(
                            containerColor = BITS_Blue,
                            contentPadding = PaddingValues(horizontal = 16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("BITS Pilani Faculty", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                                Text("Hardware Integration Lab", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
                            }
                        }
                    }
                ) { innerPadding ->
                    EffectiveCameraScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun EffectiveCameraScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Launcher for Hardware Camera Session
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        capturedBitmap = bitmap
    }

    // Launcher for System Permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) cameraLauncher.launch()
        else Toast.makeText(context, "Hardware access denied", Toast.LENGTH_SHORT).show()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BITS_Blue, Color.Black))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- PROFESSIONAL VIEWPORT ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Color.Black)
                    .border(2.dp, BITS_Yellow.copy(alpha = 0.3f), RoundedCornerShape(32.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (capturedBitmap != null) {
                    Image(
                        bitmap = capturedBitmap!!.asImageBitmap(),
                        contentDescription = "Captured Hardware Data",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.PhotoCamera,
                            contentDescription = null,
                            tint = BITS_Red,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("SENSOR IDLE", color = Color.Gray, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // --- CONTROL PANEL (Glassmorphism Style) ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                border = androidx.compose.foundation.BorderStroke(1.dp, BITS_Yellow.copy(alpha = 0.2f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("HARDWARE STATUS", color = BITS_Yellow, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Interaction: App → API → HAL → Sensor", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // REJECT / DELETE ACTION
                        IconButton(
                            onClick = { capturedBitmap = null },
                            enabled = capturedBitmap != null
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Clear",
                                tint = if (capturedBitmap != null) BITS_Red else Color.Gray
                            )
                        }

                        // CAPTURE ACTION (Main Engineering Focus)
                        LargeFloatingActionButton(
                            onClick = {
                                val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                                if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                                    cameraLauncher.launch()
                                } else {
                                    permissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            containerColor = BITS_Yellow,
                            contentColor = BITS_Blue,
                            shape = CircleShape
                        ) {
                            Icon(Icons.Default.Camera, contentDescription = "Capture", modifier = Modifier.size(36.dp))
                        }

                        // INFO / REFRESH
                        IconButton(onClick = { /* Could show EXIF hardware data here */ }) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = "Status", tint = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (capturedBitmap != null) "IMAGE STORED IN RAM" else "WAITING FOR TRIGGER",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}