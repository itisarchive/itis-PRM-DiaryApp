package pl.edu.pja.kdudek.diaryapp.ui.state

import android.graphics.Bitmap
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import pl.edu.pja.kdudek.diaryapp.ui.model.Drawing

sealed interface PhotoEditState {
    object Loading : PhotoEditState

    @Stable
    data class Data(
        val image: Bitmap?,
        val drawings: List<Drawing>,
        val currentColor: Color,
        val currentStrokeWidth: Float
    ) : PhotoEditState
}
