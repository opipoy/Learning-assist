package com.opipoy.learningassist.ui.screens

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.opipoy.learningassist.logic.ai.GeminiTextPart
import com.opipoy.learningassist.logic.ai.Planner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class HomeViewModel : ViewModel() {
    private lateinit var geminiChat: Planner
    var isLoading by mutableStateOf(false)

    fun init(context: Context) {
        geminiChat = Planner(context)
        viewModelScope.launch {
            geminiChat.getApiKey()
        }
    }

    fun sendMessage(message: String, uri: Uri, context: Context) {
        isLoading = true
        viewModelScope.launch(Dispatchers.IO) {
            val reply = geminiChat.sendMessage(message, uri)
            val processed = (geminiChat.processMessage(reply).parts as List<GeminiTextPart>)[0].content
            withContext(Dispatchers.Main) {
                isLoading = false
                File(context.filesDir,"Plan.json").writeText(processed)
                File(context.filesDir,"Info.json").writeText("No Info Collected Yet")
            }
        }
    }
}
@Composable
fun PlanBar(){

    val context = LocalContext.current
    val viewModel: HomeViewModel = viewModel()
    var uri by remember { mutableStateOf<Uri?>(null) }

    fun sendChat(message: String){
        if (uri == null) {
            error("You did not add a file yet")
        }
        viewModel.sendMessage(message, uri!!, context)
    }

    LaunchedEffect(Unit) {
        viewModel.init(context)
    }

    ChatBar({sendChat(it)}, isLoading = viewModel.isLoading, true, {fileUri -> uri=fileUri})
}
@Composable
fun HomeScreen(paddingValues: PaddingValues) {
    Surface(modifier = Modifier.fillMaxSize().padding(PaddingValues())) {
        val context = LocalContext.current
        Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            var planExists by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                planExists = File(context.filesDir, "Path.json").exists()
            }
            if (!planExists) {
                PlanBar()
                Text("⛔ Warning!!! without setting up the plan it'll just wont work!!! ⛔", modifier = Modifier.background(Color(1f, 0f, 0f, 0.5f)))
            }
        }
    }
}
