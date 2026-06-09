package com.opipoy.learningassist.logic.ai

import android.content.Context
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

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
class ChatConnectGemini(var context: Context) : ConnectGemini(
    context,
    sysInstructionPath = "sysinstructions/chat_instructions.txt",
    modelVersion = "gemini-3.5-flash"
) {
    override fun getInstructions(): String {
        var instructions = super.getInstructions()
        val planFile = File(context.filesDir,"Plan.json").takeIf { it.exists() }?.readText() ?: ""
        val infoFile = File(context.filesDir, "Info.json").takeIf { it.exists() }?.readText() ?: ""
        val formatted = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        return "$instructions\n[Plan File Content]\n$planFile\n[Info File]\n$infoFile\n[Date + Time]$formatted"
    }
    var contents: GeminiContents = GeminiContents(arrayListOf())
    override fun sendMessage(message: String): String {
        contents.addContent(GeminiParts("user", listOf(GeminiTextPart("text", message))))
        val response = super.sendMessage(message)
        contents.addContent(processMessage(response))
        return response
    }

    override fun makeMessage(message: String): GeminiBody {
        return GeminiBody(
            contents = contents.contents
            ,
            systemInstruction = GeminiParts(role=null, parts = listOf(GeminiTextPart("text", getInstructions())))
        )
    }
}
