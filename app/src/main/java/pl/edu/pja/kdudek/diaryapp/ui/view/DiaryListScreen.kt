package pl.edu.pja.kdudek.diaryapp.ui.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryListState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryListViewModel

@Composable
fun DiaryListScreen(
    listViewModel: DiaryListViewModel,
    onEntryClick: (DiaryEntry) -> Unit
) {
    val state by listViewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        listViewModel.loadEntries()
    }

    LaunchedEffect(state) {
        if (state is DiaryListState.Data && (state as DiaryListState.Data).errorMessage != null) {
            val msgRes = (state as DiaryListState.Data).errorMessage!!
            Toast.makeText(context, context.getString(msgRes), Toast.LENGTH_LONG)
                .show()
        }
    }

    when (state) {
        is DiaryListState.Data -> {
            val entries = (state as DiaryListState.Data).entries
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                items(entries) { entry ->
                    DiaryListItem(entry = entry, onClick = { onEntryClick(entry) })
                }
            }
        }

        DiaryListState.Loading -> {
            LoadingView()
        }
    }
}

@Composable
fun DiaryListItem(
    entry: DiaryEntry,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(8.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = entry.content,
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            entry.photoUri?.let { photo ->
                AsyncImage(
                    model = photo,
                    contentDescription = stringResource(id = R.string.entry_photo_desc),
                    modifier = Modifier
                        .size(64.dp)
                        .padding(start = 8.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiaryListScreenPreview() {
    val sampleEntries = List(10) { i ->
        DiaryEntry(
            id = "$i",
            title = "Diary Entry $i",
            content = "Sample content of entry $i"
        )
    }
    DiaryAppTheme {
        LazyColumn {
            items(sampleEntries) { entry ->
                DiaryListItem(entry = entry, onClick = {})
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}
