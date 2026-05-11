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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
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
    
    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        if (!permissionGranted) {
            TextButton(onClick = {
                launcher.launch(Manifest.permission.CAMERA)
            }) {
                Text("Request Permissions")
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
            TextButton(onClick = {
                showCamera = true
            }) {
                Text(if (capturedImageUri == null) "Open Camera" else "Retake Picture")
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
                        if (uri != null) {
                            capturedImageUri = uri
                            showCamera = false
                        }
                        takePicture = false
                    }
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TextButton(onClick = {
                    takePicture = true
                }) {
                    Text("Capture Image")
                }

                TextButton(onClick = {
                    showCamera = false
                }) {
                    Text("Back")
                }
            }
        }
    }
}
