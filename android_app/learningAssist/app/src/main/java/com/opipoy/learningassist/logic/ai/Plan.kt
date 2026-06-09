package com.opipoy.learningassist.logic.ai

import android.content.Context
import android.net.Uri
import android.util.Log
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter


class Planner(context: Context) : ConnectGemini(
    context,
    sysInstructionPath = "sysinstructions/planner_instructions.txt",
    modelVersion = "gemini-3.1-pro-preview"
) {
    var uri: Uri? = null
    var fileNum = 0
    override fun getInstructions(): String {
        var instructions = super.getInstructions()
        val formatted = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
        return "$instructions\n[Date + Time]$formatted"
    }

    fun makeMessage(message: String, fileUri: String): GeminiBody {
        Log.d("uri", fileUri)
        return GeminiBody(
            contents = arrayListOf(
                GeminiParts(
                    "user", listOf(
                        GeminiTextPart("text", message),
                        GeminiPDFPart(GeminiFileData(file_uri = fileUri))
                    )
                )
            ),
            systemInstruction = GeminiParts(
                role = null,
                parts = listOf(GeminiTextPart("text", getInstructions()))
            )
        )
    }

    override fun makeMessage(message:String): GeminiBody{
        if (this.uri == null){
            error("makeMessage initialized without setting up the uri")
        }
        val fileUri = uploadPdfToGemini(uri!!, "PDF material no.$fileNum")
        val googleUri = fileUri ?: error("Google did not return any uri")
        fileNum++
        Log.d("message", makeMessage(message, googleUri).toString())
        return makeMessage(message, googleUri)
    }

    fun sendMessage(message: String, uri: Uri): String {
        this.uri = uri
        val response = super.sendMessage(message)
        return response
    }

    override fun sendMessage(message: String): String {
        error("sendMessage using only string is not supported when in the Planning model")
    }

}
