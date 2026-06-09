package com.opipoy.learningassist.logic.ai

import android.content.Context
import android.net.Uri
import com.opipoy.learningassist.logic.settings.SettingsManager
import com.squareup.moshi.FromJson
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.adapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

// # plan: there are three AI models:
// - chat model -> a model which the user can chat with, its talkative and helpfull
// - plan model -> the model used for planning the sqedual
// - execution model -> the model used to execute the plan made by the plan model.
// it is the one called when a notification is called  and assigns a new one if the use doesn't open the app
// the dynamic goes like that: user interacts with chat only, but it has the info that the excecution collected...
// it will be clarified on the next explanation
// # the files:
// there are 3 files the the models use:
// - the plan: when the app is initialized the planner creates it.
// this includes a very concise summery of the material and the plan for the sqedual for learning it.
// it is used only by the program so the sqeduals would be applied
// - the info file:
// its a collection of all the information from both the chat and the execution...
// for example the user didn't show up for a lesson, it'll be wrote in the info file
//

// Gemini input
private val moshi =
    Moshi.Builder().add(GeminiPartAdapter()).add(ArrayListAdapter()).addLast(KotlinJsonAdapterFactory()).build()

sealed class GeminiPart
class GeminiTextPart(val type: String, val content: String): GeminiPart()
class GeminiFileData(val mime_type:String = "application/pdf", val file_uri: String)
class GeminiPDFPart(val file_data: GeminiFileData): GeminiPart()

class GeminiPartAdapter {
    @ToJson
    fun toJson(part: GeminiPart): Map<String, Any> = when (part) {
        is GeminiTextPart -> mapOf(part.type to part.content)
        is GeminiPDFPart -> mapOf("file_data" to mapOf(
            "mime_type" to part.file_data.mime_type,
            "file_uri" to part.file_data.file_uri
        ))
        else -> throw UnsupportedOperationException("Unknown part type")
    }
    @FromJson
    fun fromJson(part: Map<String, String>): GeminiPart {
        val type = part.keys.first()
        val content = part.getValue(type)
        return GeminiTextPart(type, content)
    }
}

class GeminiParts(var role: String?, var parts: List<GeminiPart>)

class GeminiBody(val systemInstruction: GeminiParts, val contents: ArrayList<GeminiParts>){
    private val adapter: JsonAdapter<GeminiBody> = moshi.adapter<GeminiBody>()
    override fun toString(): String {
        return adapter.toJson(this)
    }
}



// Gemini output
class GeminiContent(var role: String, var parts: List<GeminiPart>) {
    private val adapter: JsonAdapter<GeminiContent> = moshi.adapter<GeminiContent>()
    override fun toString(): String {
        return adapter.toJson(this)
    }
}

class GeminiCandidate(val content: GeminiContent, val finishReason: String, val index: Int)
class GeminiCandidates(val candidates: List<GeminiCandidate>)

// for some reason ArrayList needs its own implementation to json
class ArrayListAdapter {
    @ToJson
    fun toJson(part: ArrayList<GeminiParts>): List<GeminiParts> {
        return part.toList()
    }

    @FromJson
    fun fromJson(part: List<GeminiParts>): ArrayList<GeminiParts> {
        return ArrayList(part)
    }
}

abstract class ConnectGemini(
    private val context: Context,
    protected val sysInstructionPath: String,
    protected val modelVersion: String,
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    protected var apiKey: String? = null
    suspend fun getApiKey() {
        apiKey = SettingsManager(context).getString("api key", "")
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(90, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .build()

    protected val requestBuilder = Request.Builder()
        .url("https://generativelanguage.googleapis.com/v1beta/models/${modelVersion}:generateContent")
        .header("Content-Type", "application/json")


    fun uploadPdfToGemini(
        pdfUri: Uri,
        displayName: String
    ): String? {

        // ── Get file size from Uri ───────────────────────────────────────────

        val fileResolver = context.contentResolver.openFileDescriptor(pdfUri, "r")
            ?: error("Could not get file size")
        val numBytes = fileResolver.statSize
        fileResolver.close()

        // ── Step 1: Start resumable upload, get upload URL ──────────────────

        val initBody = """{"file": {"display_name": "$displayName"}}"""
            .toRequestBody("application/json".toMediaType())

        val initRequest = Request.Builder()
            .url("https://generativelanguage.googleapis.com/upload/v1beta/files?key=$apiKey")
            .post(initBody)
            .header("X-Goog-Upload-Protocol", "resumable")
            .header("X-Goog-Upload-Command", "start")
            .header("X-Goog-Upload-Header-Content-Length", numBytes.toString())
            .header("X-Goog-Upload-Header-Content-Type", "application/pdf")
            .build()

        var uploadUrl: String = ""

        httpClient.newCall(initRequest).execute().use { response ->
            uploadUrl = response.header("x-goog-upload-url")
                ?: error("No upload URL in response headers")
        }

        // ── Step 2: Upload the actual PDF bytes from Uri ─────────────────────

        val inputStream = context.contentResolver.openInputStream(pdfUri)
            ?: error("Could not open PDF stream")

        val pdfBytes = inputStream.use { it.readBytes() }

        val pdfBody = pdfBytes.toRequestBody("application/pdf".toMediaType())

        val uploadRequest = Request.Builder()
            .url(uploadUrl)
            .post(pdfBody)
            .header("Content-Length", numBytes.toString())
            .header("X-Goog-Upload-Offset", "0")
            .header("X-Goog-Upload-Command", "upload, finalize")
            .build()

        httpClient.newCall(uploadRequest).execute().use { response ->
            val responseBody = response.body.string()

            val json = JSONObject(responseBody)
            return json.getJSONObject("file").getString("uri")
        }
    }

    open fun getInstructions(): String {
        return context.assets.open(sysInstructionPath).bufferedReader().use { it.readText() }
    }

    open fun makeMessage(message: String): GeminiBody {
        return GeminiBody(
            contents = arrayListOf(GeminiParts("user", listOf(GeminiTextPart("text", message)) ))
            ,
            systemInstruction = GeminiParts(role=null, parts = listOf(GeminiTextPart("text", getInstructions())))
        )
    }

    open fun sendMessage(message: String): String {
        var responseStr: String?
        apiKey?.let { key ->
            if (key == "") throw Exception("No API key set")
            val jsonifiedMessage = makeMessage(message).toString()
            val request = requestBuilder
                .header("x-goog-api-key", key)
                .post(jsonifiedMessage.trimMargin().toRequestBody())
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw okio.IOException("Unexpected code $response")
                responseStr = response.body.string()
            }
        } ?: throw Exception("Please run getApiKey() first")
        return responseStr ?: throw Exception("Failed to get response")
    }

    open fun processMessage(message: String): GeminiContent {
        val adapter = moshi.adapter<GeminiCandidates>()
        val candidates = adapter.fromJson(message) ?: throw Exception("Failed to parse message")
        return candidates.candidates[0].content
    }
}

