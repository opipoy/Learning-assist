package com.opipoy.learningassist.ui.screens

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.opipoy.learningassist.ui.comps.ChatBar
import com.opipoy.learningassist.ui.comps.Message
import com.opipoy.learningassist.ui.comps.MessageBubble
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.opipoy.learningassist.logic.ai.ChatConnectGemini
import com.opipoy.learningassist.logic.ai.GeminiTextPart
import com.opipoy.learningassist.logic.ai.Planner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChatViewModel : ViewModel() {
    val conversation = mutableStateListOf<Message>()
    private lateinit var geminiChat: ChatConnectGemini
    var isUploading by mutableStateOf(false)
    var isLoading by mutableStateOf(false)

    fun init(context: Context) {
        geminiChat = ChatConnectGemini(context)
        viewModelScope.launch {
            geminiChat.getApiKey()
        }
    }

    fun sendMessage(message: String) {
        isLoading = true
        conversation.add(Message(message, true))
        viewModelScope.launch(Dispatchers.IO) {
            val reply = geminiChat.sendMessage(message)
            val processed = (geminiChat.processMessage(reply).parts as List<GeminiTextPart>)[0].content
            withContext(Dispatchers.Main) {
                conversation.add(Message(processed, false))
                isLoading = false
            }
        }
    }
}
@Composable
fun ChatInterface(paddingValues: PaddingValues) {
    val context = LocalContext.current
    val viewModel: ChatViewModel = viewModel()

    fun sendChat(message: String){
        viewModel.sendMessage(message)
    }

    LaunchedEffect(Unit) {
        viewModel.init(context)
    }

    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.padding(paddingValues).background(Color.Transparent),
        bottomBar = { ChatBar({sendChat(it)}, isLoading = viewModel.isLoading)}
    ) { padding ->
        LazyColumn(Modifier.padding(padding)) {
            var conv = viewModel.conversation
            items(conv.size) { i ->
                MessageBubble(conv[i])
            }
        }
    }
}