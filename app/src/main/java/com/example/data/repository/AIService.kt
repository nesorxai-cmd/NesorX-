package com.example.data.repository

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

// Models
data class GeminiRequest(val contents: List<Content>)
data class Content(val parts: List<Part>)
data class Part(val text: String)

data class GeminiResponse(val candidates: List<Candidate>?)
data class Candidate(val content: Content?)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

class AIService {
    private val api: GeminiApiService = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(GeminiApiService::class.java)

    suspend fun semanticSearch(query: String, allSongs: List<String>): List<String> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        try {
            val prompt = """
                You are a smart music search engine. The user is searching for: "$query"
                Here is a list of available songs:
                ${allSongs.joinToString("\n")}
                
                Return a comma-separated list of the exact song titles that best match the query context, mood, or lyrics.
                If none match well, return nothing. Do not include any other text.
            """.trimIndent()
            
            val request = GeminiRequest(listOf(Content(listOf(Part(prompt)))))
            val response = api.generateContent(BuildConfig.GEMINI_API_KEY, request)
            
            val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            text.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
