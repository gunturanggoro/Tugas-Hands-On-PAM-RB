package com.itera.pam.p10.latihan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p10.MockAiRepository
import kotlinx.coroutines.launch

// Hands-on 3: AI-Powered Chat UI
// Tugas: buat UI chat sederhana: TextField input, tombol "Kirim", daftar
// bubble pesan (isUser: Boolean, text: String) yang bisa di-scroll, dan
// indikator loading saat menunggu jawaban dari AiRepository.ask()
// (pakai MockAiRepository() secara default).

data class ChatMessage(val isUser: Boolean, val text: String)

@Composable
fun Handson3Screen() {
    // TODO 1: state daftar pesan.
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    // TODO 2: state input dan loading.
    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val repository = remember { MockAiRepository() }

    // TODO 3: susun Column.
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hands-on 3: Chat dengan AI")
        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // LazyColumn butuh tinggi terbatas; parent Column di bawah fillMaxSize.
            items(messages) { pesan ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = if (pesan.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Text(pesan.text)
                }
            }
        }
        if (isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(8.dp))
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Pesan") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    // TODO 4: kirim pesan.
                    if (input.isBlank()) return@Button
                    val pertanyaan = input
                    messages = messages + ChatMessage(isUser = true, text = pertanyaan)
                    input = ""
                    isLoading = true
                    scope.launch {
                        val jawaban = repository.ask(pertanyaan).getOrElse { "Error: ${it.message}" }
                        messages = messages + ChatMessage(isUser = false, text = jawaban)
                        isLoading = false
                    }
                }
            ) {
                Text("Kirim")
            }
        }
    }
}
