package com.opipoy.learningassist.ui.screens

import android.content.Context
import android.util.Log
import android.view.Surface
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import com.opipoy.learningassist.App
import com.opipoy.learningassist.logic.ai.ChatGemini
import com.opipoy.learningassist.ui.comps.ChatBar
import com.opipoy.learningassist.ui.comps.Message
import com.opipoy.learningassist.ui.comps.MessageBubble
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher

class ChatViewModel : ViewModel() {
    val conversation = mutableStateListOf<Message>()
    private lateinit var geminiChat: ChatGemini

    fun init(context: Context) {
        geminiChat = ChatGemini(context)
        viewModelScope.launch {
            geminiChat.getApiKey()
        }
    }

    fun sendMessage(message: String) {
        conversation.add(Message(message, true))
        viewModelScope.launch(Dispatchers.IO) {
            val reply = geminiChat.sendMessage(message)
            val processed = geminiChat.processMessage(reply).parts[0].content
            withContext(Dispatchers.Main) {
                conversation.add(Message(processed, false))
            }
        }
    }
}
@Composable
fun ChatInterface(paddingValues: PaddingValues) {
    val context = LocalContext.current
    val viewModel: ChatViewModel = viewModel()

    LaunchedEffect(Unit) {
        viewModel.init(context)
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.padding(paddingValues).background(Color.Transparent),
        bottomBar = { ChatBar { viewModel.sendMessage(it)} }
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            var conv = viewModel.conversation
            items(conv.size) { i ->
                MessageBubble(conv[i])
            }
        }
    }
}