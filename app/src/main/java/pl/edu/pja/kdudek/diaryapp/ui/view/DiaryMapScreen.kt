package pl.edu.pja.kdudek.diaryapp.ui.view

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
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
            Toast.makeText(context, (state as DiaryMapState.Data).errorMessage, Toast.LENGTH_LONG).show()
        }
    }

    when (state) {
        is DiaryMapState.Data -> {
            val entries = (state as DiaryMapState.Data).entries
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Map showing ${entries.size} entries (to be implemented)")
            }
        }

        DiaryMapState.Loading -> {
            LoadingView()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiaryMapScreenPreview() {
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
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Map showing ${sampleEntries.size} entries (preview)")
        }
    }
}
