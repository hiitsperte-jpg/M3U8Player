package com.m3u8player

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.m3u8player.data.AppDatabase
import com.m3u8player.data.StarterStreams
import com.m3u8player.data.StreamEntity
import com.m3u8player.ui.AppTheme
import com.m3u8player.ui.PlayerScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val openUrl = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.dataString
        enableEdgeToEdge()
        setContent {
            AppTheme {
                Root(openUrl)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Root(openUrl: String?) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = AppDatabase.get(context).streamDao()
    val streams by dao.all().collectAsState(initial = emptyList())
    var playing by remember { mutableStateOf<StreamEntity?>(null) }
    var showAdd by remember { mutableStateOf(false) }

    // Seed the built-in free channels once.
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (dao.count() == 0) {
            StarterStreams.list.forEach { dao.insert(it) }
        }
    }

    playing?.let { stream ->
        PlayerScreen(name = stream.name, url = stream.url, onClose = { playing = null })
        return
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add stream")
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("M3U8 Player", style = MaterialTheme.typography.titleLarge)
            Text(
                "HLS (.m3u8), DASH (.mpd) and MP4. Paste any stream you have rights to, or tap a starter channel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            openUrl?.let {
                Card(
                    onClick = { playing = StreamEntity(url = it, name = "Opened link", addedAt = System.currentTimeMillis()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Open link from outside the app", style = MaterialTheme.typography.titleSmall)
                        Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(streams, key = { it.url }) { stream ->
                    Card(onClick = { playing = stream }) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(stream.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    (if (stream.builtIn) "Built-in free channel · " else "") + stream.url,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            IconButton(onClick = { scope.launch { dao.delete(stream.url) } }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove stream")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add stream") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("Stream URL (.m3u8, .mpd, .mp4)") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clean = url.trim()
                        if (clean.startsWith("http")) {
                            scope.launch {
                                dao.insert(
                                    StreamEntity(
                                        url = clean,
                                        name = name.ifBlank { "Stream" },
                                        addedAt = System.currentTimeMillis()
                                    )
                                )
                            }
                            showAdd = false
                            playing = StreamEntity(url = clean, name = name.ifBlank { "Stream" }, addedAt = System.currentTimeMillis())
                        }
                    },
                    enabled = url.trim().startsWith("http")
                ) { Text("Add and play") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}
