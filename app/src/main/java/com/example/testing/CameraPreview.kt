package com.example.testing

import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.Executors

@Composable
fun CameraPreview(
    shouldCapture: Boolean,
    onImageCaptured: (Uri?) -> Unit
){
    val context = LocalContext.current
    val lifeCycleOwner = LocalLifecycleOwner.current

    //setting up the analysis on a separate thread to reduce the lag
    val cameraExecutor = remember {
        Executors.newSingleThreadExecutor()
    }

    val imageCapture = remember {
        ImageCapture.Builder().build()
    }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
        }
    }

    LaunchedEffect(shouldCapture) {
        if (shouldCapture) {
            val name = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss-SSS", Locale.US)
                .format(System.currentTimeMillis())
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT > Build.VERSION_CODES.P) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/CameraX-Image")
                }
            }

            val outputOptions = ImageCapture.OutputFileOptions
                .Builder(context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                .build()

            imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageSavedCallback {
                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                        Toast.makeText(context, "Image Saved: ${outputFileResults.savedUri}", Toast.LENGTH_SHORT).show()
                        onImageCaptured(outputFileResults.savedUri)
                    }

                    override fun onError(exception: ImageCaptureException) {
                        Log.e("CameraPreview", "Capture failed", exception)
                        onImageCaptured(null)
                    }
                }
            )
        }
    }

    AndroidView(
        factory = {
            ctx ->
            val previewView = PreviewView(ctx)

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener(
                {
                    val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                    val imageAnalysis = ImageAnalysis.Builder().
                    setBackpressureStrategy(STRATEGY_KEEP_ONLY_LATEST).
                        setTargetResolution(Size(640, 480)).
                            build()
                    

                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                try{

                    cameraProvider.unbindAll()

                    cameraProvider.bindToLifecycle(
                        lifeCycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture,
                    )
                }
                catch (e: Exception){
                    e.printStackTrace()
                }
            },
                ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}
