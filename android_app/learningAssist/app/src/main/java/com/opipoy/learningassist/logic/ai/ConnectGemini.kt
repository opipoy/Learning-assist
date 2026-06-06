package com.opipoy.learningassist.logic.ai

import android.content.Context
import com.opipoy.learningassist.logic.settings.SettingsManager
import com.squareup.moshi.FromJson
import com.squareup.moshi.Json
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.ToJson
import com.squareup.moshi.adapter
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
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

class GeminiPart(val type: String, val content: String)
class GeminiPartAdapter {
    @ToJson
    fun toJson(part: GeminiPart): Map<String, String> {
        return mapOf(part.type to part.content)
    }

    @FromJson
    fun fromJson(part: Map<String, String>): GeminiPart {
        val type = part.keys.first()
        val content = part.getValue(type)
        return GeminiPart(type, content)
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

abstract class GeminiModel(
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
    fun getInstructions(): String {
        return context.assets.open(sysInstructionPath).bufferedReader().use { it.readText() }
    }

    open fun makeMessage(message: String): GeminiBody {
        return GeminiBody(
            contents = arrayListOf(GeminiParts("user", listOf(GeminiPart("text", message)) ))
            ,
            systemInstruction = GeminiParts(role=null, parts = listOf(GeminiPart("text", getInstructions())))
        )
    }

    open fun sendMessage(message: String): String {
        var responseStr: String?
        apiKey?.let { key ->
            if (key == "") throw Exception("No API key set")
            val jsonifiedMessage = makeMessage(message).toString()
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/${modelVersion}:generateContent")
                .header("x-goog-api-key", key)
                .header("Content-Type", "application/json")
                .post(jsonifiedMessage.trimMargin().toRequestBody())
                .build()
            // "https://generativelanguage.googleapis.com/v1beta/models/${modelVersion}:generateContent"
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw okio.IOException("Unexpected code $response")
                responseStr = response.body.string()
            }
        } ?: throw Exception("Please run getApiKey() first")
        return responseStr ?: throw Exception("Failed to get response")
    }

    fun processMessage(message: String): GeminiContent {
        val adapter = moshi.adapter<GeminiCandidates>()
        val candidates = adapter.fromJson(message) ?: throw Exception("Failed to parse message")
        return candidates.candidates[0].content
    }
}

