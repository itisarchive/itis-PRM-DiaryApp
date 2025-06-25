package pl.edu.pja.kdudek.diaryapp.ui.view

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryMapState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryMapViewModel

@Composable
fun DiaryMapScreen(
    mapViewModel: DiaryMapViewModel
) {
    val state by mapViewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        mapViewModel.loadEntries()
    }

    LaunchedEffect(state) {
        if (state is DiaryMapState.Data && (state as DiaryMapState.Data).errorMessage != null) {
            val msgRes = (state as DiaryMapState.Data).errorMessage!!
            Toast.makeText(context, context.getString(msgRes), Toast.LENGTH_LONG)
                .show()
        }
    }

    EntriesMap(
        state = state
    )
}

@Composable
private fun EntriesMap(
    state: DiaryMapState,
) {
    when (state) {
        is DiaryMapState.Data -> {
            val entries = state.entries

            val cameraPositionState = rememberCameraPositionState {
                if (entries.isNotEmpty()) {
                    val first = entries.first()
                    position = CameraPosition.fromLatLngZoom(
                        LatLng(first.latitude!!, first.longitude!!),
                        12f
                    )
                }
            }

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(zoomControlsEnabled = true)
            ) {
                entries.forEach { entry ->
                    if (entry.latitude != null && entry.longitude != null) {
                        Marker(
                            state = rememberUpdatedMarkerState(
                                position = LatLng(
                                    entry.latitude,
                                    entry.longitude
                                )
                            ),
                            title = entry.title,
                            snippet = entry.content.take(30)
                        )
                    }
                }
            }
        }

        DiaryMapState.Loading -> {
            LoadingView()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EntriesMapPreview() {
    val sampleEntries = listOf(
        DiaryEntry(
            id = "1",
            title = "Entry1",
            content = "...",
            latitude = 52.2297,
            longitude = 21.0122
        ),
        DiaryEntry(
            id = "2",
            title = "Entry2",
            content = "...",
            latitude = 51.1079,
            longitude = 17.0385
        )
    )
    DiaryAppTheme {
        EntriesMap(
            state = DiaryMapState.Data(sampleEntries, null)
        )
    }
}
