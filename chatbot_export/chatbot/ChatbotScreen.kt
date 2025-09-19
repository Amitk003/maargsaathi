package com.techmania.maargdarshak.users.ui.screen.chatbot

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.ai.client.generativeai.GenerativeModel
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.techmania.maargdarshak.BuildConfig
import com.techmania.maargdarshak.ui.theme.LightGrey
import com.techmania.maargdarshak.ui.theme.PurpleGrey80
import com.techmania.maargdarshak.ui.theme.PurplePrimary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun ChatbotScreen(navController: NavController, viewModel: ChatbotViewModel = hiltViewModel()) {
    var message by remember { mutableStateOf("") }
    val context = LocalContext.current
    var textToSpeech: TextToSpeech? by remember { mutableStateOf(null) }
    var ttsInitialized by remember { mutableStateOf(false) }
    val permissionState = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    fun sendMessage(userMessage: String) {
        message = ""
        viewModel.sendMessage(userMessage)
    }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            val result = it.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val userMessage = result?.get(0).toString()
            sendMessage(userMessage)
        }
    }

    remember {
        textToSpeech = TextToSpeech(context) {
            if (it == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale("hi", "IN")
                ttsInitialized = true
            }
        }
    }

    LaunchedEffect(ttsInitialized) {
        if (ttsInitialized) {
            textToSpeech?.speak(viewModel.messages.last().message, TextToSpeech.QUEUE_FLUSH, null, "welcome_message")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            textToSpeech?.stop()
            textToSpeech?.shutdown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Maargsaathi") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(viewModel.messages) { msg ->
                    ChatBubble(chatMessage = msg)
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PurpleGrey80
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = message,
                        onValueChange = { message = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        placeholder = { Text(text = "Type a message") },
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = LightGrey,
                            focusedContainerColor = LightGrey,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent
                        ),
                        trailingIcon = {
                            IconButton(onClick = { sendMessage(message) }) {
                                Icon(imageVector = Icons.Default.Send, contentDescription = "Send")
                            }
                        }
                    )
                    IconButton(
                        onClick = { 
                            if (permissionState.status.isGranted) {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
                                val pm = context.packageManager
                                val activities = pm.queryIntentActivities(intent, 0)
                                if (activities.size > 0) {
                                    speechLauncher.launch(intent)
                                } else {
                                    // Handle case where no speech recognition activity is found
                                    // e.g., show a Toast message to the user
                                    // Toast.makeText(context, "No speech recognition app found", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                permissionState.launchPermissionRequest()
                            }
                         },
                        modifier = Modifier.background(PurplePrimary, CircleShape)
                    ) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = "Mic", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(chatMessage: ChatMessage) {
    val bubbleColor = if (chatMessage.isUser) LightGrey else PurpleGrey80
    val alignment = if (chatMessage.isUser) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = chatMessage.message,
                modifier = Modifier.padding(12.dp),
                color = Color.Black
            )
        }
    }
}
