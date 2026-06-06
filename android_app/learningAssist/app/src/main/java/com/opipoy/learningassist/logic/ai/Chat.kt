package com.opipoy.learningassist.logic.ai

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.opipoy.learningassist.App

class GeminiContents(
    var contents: ArrayList<GeminiParts>
){
    fun getContext(index: Int): GeminiContent {
        return contents[index].role?.let { role -> GeminiContent(role = role, parts = contents[index].parts) } ?:
        throw Exception("No role found for index $index")
    }
    fun addContent(content: GeminiContent) {
        contents.add(GeminiParts(content.role, content.parts))
    }
    fun addContent(content: GeminiParts) {
        contents.add(content)
    }
}
class ChatGemini(context: Context) : GeminiModel(
    context,
    sysInstructionPath = "sysinstructions/chat_instructions.txt",
    modelVersion = "gemini-3.1-flash-lite"
) {
    var contents: GeminiContents = GeminiContents(arrayListOf())
    override fun sendMessage(message: String): String {
        contents.addContent(GeminiParts("user", listOf(GeminiPart("text", message))))
        val response = super.sendMessage(message)
        contents.addContent(processMessage(response))
        return response
    }

    override fun makeMessage(message: String): GeminiBody {
        return GeminiBody(
            contents = contents.contents
            ,
            systemInstruction = GeminiParts(role=null, parts = listOf(GeminiPart("text", getInstructions())))
        )
    }
}
