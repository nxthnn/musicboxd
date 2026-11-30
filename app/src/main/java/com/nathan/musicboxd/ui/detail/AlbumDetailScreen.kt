package com.nathan.musicboxd.ui.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nathan.musicboxd.data.repository.Track
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.nathan.musicboxd.ui.components.coverArtUrl

@Composable
fun AlbumDetailScreen(
    albumId: String,
    onBack: () -> Unit,
    viewModel: AlbumDetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(albumId) {
        viewModel.load(albumId)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) {
            Text("Back")
        }
        Spacer(Modifier.height(16.dp))

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            state.errorMessage != null -> Column(
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.errorMessage.orEmpty())
                Spacer(Modifier.height(12.dp))
                Button(onClick = viewModel::retry) {
                    Text("Retry")
                }
            }

            state.album != null -> LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val album = state.album!!
                item {
                    AsyncImage(
                        model = coverArtUrl(albumId),
                        contentDescription = "Cover of ${album.title}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(album.title, style = MaterialTheme.typography.headlineSmall)
                    Text(album.artist, style = MaterialTheme.typography.titleMedium)
                    album.year?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
                    Spacer(Modifier.height(12.dp))
                }
                item {
                    LogListenSection(
                        rating = state.rating,
                        note = state.note,
                        isSaving = state.isSaving,
                        savedMessage = state.savedMessage,
                        onRatingChange = viewModel::onRatingChange,
                        onNoteChange = viewModel::onNoteChange,
                        onSave = { viewModel.saveListen(albumId) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
                items(album.tracks) { track ->
                    TrackRow(track)
                }
            }
        }
    }
}

@Composable
private fun LogListenSection(
    rating: Int,
    note: String,
    isSaving: Boolean,
    savedMessage: String?,
    onRatingChange: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Log this listen", style = MaterialTheme.typography.titleMedium)

        Row {
            (1..5).forEach { star ->
                Text(
                    text = if (star <= rating) "★" else "☆",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .clickable { onRatingChange(star) }
                        .padding(end = 4.dp)
                )
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = onNoteChange,
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = onSave, enabled = !isSaving) {
            Text(if (isSaving) "Saving..." else "Save to diary")
        }

        savedMessage?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun TrackRow(track: Track) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("${track.number}. ${track.title}")
        Text(track.lengthSeconds?.let { "%d:%02d".format(it / 60, it % 60) }.orEmpty())
    }
}