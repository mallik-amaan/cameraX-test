package com.example.testing

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

@Composable
fun CameraScreen(){
    var permissionGranted by remember { mutableStateOf(false) }
    var showCamera by remember { mutableStateOf(false) }
    var takePicture by remember { mutableStateOf(false) }
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ){ granted ->
        permissionGranted = granted
    }

    // Design configuration for buttons
    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color.Blue,
        contentColor = Color.White
    )
    val standardButtonModifier = Modifier
        .width(250.dp)
        .height(60.dp)
        .padding(5.dp)
    
    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        if (!permissionGranted) {
            Button(
                modifier = standardButtonModifier.height(100.dp),
                colors = buttonColors,
                onClick = {
                launcher.launch(Manifest.permission.CAMERA)
            }) {
                Text(text = "Request Permissions", fontSize = 12.sp)
            }
        } else if (!showCamera) {
            if (capturedImageUri != null) {
                AsyncImage(
                    model = capturedImageUri,
                    contentDescription = "Captured Image",
                    modifier = Modifier.size(300.dp).padding(10.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Button(
                modifier = standardButtonModifier,
                colors = buttonColors,
                onClick = {
                showCamera = true
            }) {
                Text(
                    text = if (capturedImageUri == null) "Open Camera" else "Retake Picture",
                    fontSize = 12.sp
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .height(500.dp)
                    .width(500.dp),
                contentAlignment = Alignment.Center
            ) {
                CameraPreview(
                    shouldCapture = takePicture,
                    onImageCaptured = { uri ->
                        capturedImageUri = uri ?: capturedImageUri
                        showCamera = false
                        takePicture = false
                    }
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    modifier = Modifier.width(180.dp).height(60.dp).padding(5.dp),
                    colors = buttonColors,
                    onClick = {
                    takePicture = true
                }) {
                    Text("Capture Image", fontSize = 12.sp)
                }

                Button(
                    modifier = Modifier.width(120.dp).height(60.dp).padding(5.dp),
                    colors = buttonColors,
                    onClick = {
                    showCamera = false
                }) {
                    Text("Back", fontSize = 16.sp)
                }
            }
        }
    }
}
