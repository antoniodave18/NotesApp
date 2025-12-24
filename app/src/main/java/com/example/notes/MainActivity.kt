package com.example.notes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Done // Centang
import androidx.compose.material.icons.filled.Close // Silang

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    NotesScreen() // Panggil layar utama
                }
            }
        }
    }
}

@Composable
fun NotesScreen(vm: NotesViewModel = viewModel()) {
    // Mengamati data dari database (otomatis update jika ada perubahan) [cite: 162]
    val notes by vm.notes.collectAsState()

    // State untuk text field input [cite: 163]
    var input by rememberSaveable { mutableStateOf("") }
    // ID catatan yang sedang diedit (null jika tidak ada) [cite: 252]
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }
    // Teks sementara saat mengedit
    var editingText by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // --- FORM INPUT ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                label = { Text("Catatan baru") }
            )
            Button(onClick = {
                vm.addNote(input) // Panggil fungsi tambah di ViewModel
                input = "" // Reset input field
            }) {
                Text("Tambah")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- DAFTAR CATATAN (LIST) ---
        LazyColumn {
            items(notes, key = { it.id }) { note ->
                val isEditing = editingId == note.id // Cek apakah baris ini sedang diedit?

                if (isEditing) {
                    // TAMPILAN MODUS EDIT
                    NoteRowEditing(
                        text = editingText,
                        onTextChange = { editingText = it },
                        onSave = {
                            val newText = editingText.trim()
                            if (newText.isNotEmpty()) {
                                vm.updateNote(note.copy(title = newText)) // Simpan ke DB [cite: 281]
                            }
                            editingId = null // Keluar mode edit
                        },
                        onCancel = { editingId = null } // Batal edit
                    )
                } else {
                    // TAMPILAN BIASA (Bisa Edit & Hapus)
                    NoteRowEditable(
                        note = note,
                        onEdit = {
                            editingId = note.id // Masuk mode edit
                            editingText = note.title // Salin teks lama ke input edit
                        },
                        onDelete = { vm.deleteNote(note) }
                    )
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun NoteRowDeletable(note: Note, onDelete: (Note) -> Unit) {
    ListItem(
        headlineContent = { Text(note.title) },
        trailingContent = {
            // Tombol Hapus (Tong Sampah) [cite: 215-218]
            IconButton(onClick = { onDelete(note) }) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus")
            }
        }
    )
}

@Composable
fun NoteRowReadOnly(note: Note) {
    ListItem(
        headlineContent = { Text(note.title) } // Tampilkan judul catatan [cite: 194]
    )
}


@Composable
fun NoteRowEditable(note: Note, onEdit: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        headlineContent = { Text(note.title) },
        trailingContent = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus")
                }
            }
        }
    )
}

@Composable
fun NoteRowEditing(
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 16.dp), // Padding dirapikan
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            label = { Text("Ubah catatan") }
        )
        IconButton(onClick = onSave) {
            Icon(Icons.Filled.Done, contentDescription = "Simpan")
        }
        IconButton(onClick = onCancel) {
            Icon(Icons.Filled.Close, contentDescription = "Batal")
        }
    }
}