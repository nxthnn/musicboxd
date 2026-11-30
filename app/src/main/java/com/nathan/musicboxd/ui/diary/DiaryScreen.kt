package com.nathan.musicboxd.ui.diary

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nathan.musicboxd.data.local.DiaryEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.nathan.musicboxd.ui.components.coverArtUrl

@Composable
fun DiaryScreen(
    onBack: () -> Unit,
    viewModel: DiaryViewModel = viewModel()
) {
    val entries by viewModel.entries.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Button(onClick = onBack) {
            Text("Back")
        }
        Spacer(Modifier.height(16.dp))
        Text("My diary", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))

        if (entries.isEmpty()) {
            Text("Nothing logged yet. Open an album and save a listen.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(entries, key = { it.id }) { entry ->
                    DiaryItem(
                        entry = entry,
                        onRatingChange = { rating -> viewModel.changeRating(entry, rating) },
                        onDelete = { viewModel.delete(entry) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DiaryItem(
    entry: DiaryEntry,
    onRatingChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AsyncImage(
                model = coverArtUrl(entry.albumId),
                contentDescription = "Cover of ${entry.albumTitle}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(entry.albumTitle, style = MaterialTheme.typography.titleMedium)
                Text(entry.artist, style = MaterialTheme.typography.bodyMedium)
                Row {
                    (1..5).forEach { star ->
                        Text(
                            text = if (star <= entry.rating) "★" else "☆",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .clickable { onRatingChange(star) }
                                .padding(end = 2.dp)
                        )
                    }
                }
                if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    formatDate(entry.loggedAt),
                    style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))