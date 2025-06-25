@file:OptIn(ExperimentalMaterial3Api::class)

package pl.edu.pja.kdudek.diaryapp.ui.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import pl.edu.pja.kdudek.diaryapp.BuildConfig
import java.io.File
import pl.edu.pja.kdudek.diaryapp.ui.state.PhotoEditState
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.PhotoEditViewModel
import kotlin.math.max
import kotlin.math.min

@Composable
fun PhotoEditScreen(
    initialUri: Uri? = null,
    onSave: (Uri) -> Unit,
    onCancel: () -> Unit,
    viewModel: PhotoEditViewModel
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf(initialUri) }
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && photoUri != null) {
                viewModel.loadImage(context, photoUri!!)
            }
        }

    if (photoUri == null) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Brak zdjęcia. Zrób zdjęcie, aby kontynuować.")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                val tempFile = File.createTempFile(
                    "photo_${System.currentTimeMillis()}_",
                    ".jpg",
                    context.cacheDir
                )
                photoUri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.provider",
                    tempFile
                )
                cameraLauncher.launch(photoUri!!)
            }) {
                Icon(imageVector = Icons.Default.Camera, contentDescription = "Zrób zdjęcie")
                Text(text = " Zrób zdjęcie")
            }
        }
    } else {
        LaunchedEffect(photoUri) {
            photoUri?.let { uri -> viewModel.loadImage(context, uri) }
        }

        var currentPath by remember { mutableStateOf<Path?>(null) }

        when (state) {
            is PhotoEditState.Data -> {
                val data = state as PhotoEditState.Data
                Scaffold(
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = { Text("Edycja zdjęcia") },
                            actions = {
                                TextButton(onClick = {
                                    photoUri?.let { uri ->
                                        viewModel.saveImage(context, uri) {
                                            onSave(uri)
                                        }
                                    }
                                }) {
                                    Text("Zapisz", color = MaterialTheme.colorScheme.primary)
                                }
                            },
                            navigationIcon = {
                                IconButton(onClick = { onCancel() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Anuluj"
                                    )
                                }
                            }
                        )
                    }
                ) { innerPadding ->
                    Column(modifier = Modifier.padding(innerPadding)) {
                        data.image?.let { bmp ->
                            val canvasSizeState = remember { mutableStateOf(IntSize.Zero) }
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .onSizeChanged { canvasSizeState.value = it }
                                    .pointerInput(data.currentColor, data.currentStrokeWidth, canvasSizeState.value) {
                                        val (scale, offsetX, offsetY) = calculateImageTransform(
                                            canvasSizeState.value,
                                            bmp.width.toFloat(),
                                            bmp.height.toFloat()
                                        )
                                        detectDragGestures(
                                            onDragStart = { offset ->
                                                val x = (offset.x - offsetX) / scale
                                                val y = (offset.y - offsetY) / scale
                                                currentPath = Path().apply { moveTo(x, y) }
                                            },
                                            onDrag = { change, _ ->
                                                val x = (change.position.x - offsetX) / scale
                                                val y = (change.position.y - offsetY) / scale
                                                currentPath?.lineTo(x, y)
                                                change.consume()
                                            },
                                            onDragEnd = {
                                                currentPath?.let { path -> viewModel.addDrawing(path) }
                                                currentPath = null
                                            },
                                            onDragCancel = { currentPath = null }
                                        )
                                    }
                            ) {
                                val (scale, offsetX, offsetY) = calculateImageTransform(
                                    canvasSizeState.value,
                                    bmp.width.toFloat(),
                                    bmp.height.toFloat()
                                )
                                withTransform({
                                    translate(offsetX, offsetY)
                                    scale(scale)
                                }) {
                                    drawImage(bmp.asImageBitmap())
                                    for (drawing in data.drawings) {
                                        drawPath(
                                            path = drawing.path,
                                            color = drawing.color,
                                            style = Stroke(
                                                width = drawing.strokeWidth,
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                    currentPath?.let { path ->
                                        drawPath(
                                            path = path,
                                            color = data.currentColor,
                                            style = Stroke(
                                                width = data.currentStrokeWidth,
                                                cap = StrokeCap.Round,
                                                join = StrokeJoin.Round
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Color.Black,
                                Color.Red,
                                Color.Green,
                                Color.Blue
                            ).forEach { color ->
                                IconButton(onClick = { viewModel.setColor(color) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Circle,
                                        contentDescription = "Wybierz kolor",
                                        tint = color,
                                        modifier = Modifier.size(if (data.currentColor == color) 36.dp else 24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Rozmiar pędzla:")
                            Slider(
                                value = data.currentStrokeWidth,
                                onValueChange = { viewModel.setStrokeWidth(it) },
                                valueRange = 1f..30f,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = { viewModel.undoLast() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Undo,
                                    contentDescription = "Cofnij"
                                )
                            }
                            IconButton(onClick = { viewModel.clearAll() }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Wyczyść"
                                )
                            }
                        }
                    }
                }
            }

            PhotoEditState.Loading -> {
                LoadingView()
            }
        }
    }
}

private fun calculateImageTransform(
    canvasSize: IntSize,
    imageWidth: Float,
    imageHeight: Float
): Triple<Float, Float, Float> {
    if (canvasSize.width == 0 || canvasSize.height == 0) {
        return Triple(1f, 0f, 0f)
    }
    val widthRatio = canvasSize.width / imageWidth
    val heightRatio = canvasSize.height / imageHeight
    val scale = if (widthRatio >= 1f && heightRatio >= 1f) {
        max(widthRatio, heightRatio)
    } else {
        min(widthRatio, heightRatio)
    }
    val scaledWidth = imageWidth * scale
    val scaledHeight = imageHeight * scale
    val offsetX = (canvasSize.width - scaledWidth) / 2f
    val offsetY = (canvasSize.height - scaledHeight) / 2f
    return Triple(scale, offsetX, offsetY)
}
