package pl.edu.pja.kdudek.diaryapp.ui.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

data class Drawing(
    val path: Path,
    val color: Color,
    val strokeWidth: Float
)
