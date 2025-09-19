package com.techmania.maargdarshak.users.ui.screen.chatbot

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope


import com.techmania.maargdarshak.data.model.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatbotViewModel @Inject constructor(
    private val chatbotRepository: ChatbotRepository
) : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()



    init {
        messages.add(ChatMessage("मैं आपकी कैसे मदद कर सकता हूँ", isUser = false))
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isNotBlank()) {
            messages.add(ChatMessage(userMessage, isUser = true))
            viewModelScope.launch {
                val extractedRouteName = extractRouteNameFromSentence(userMessage)
                val route = chatbotRepository.getRouteDetails(extractedRouteName)
                if (route != null) {
                    val tripDetailsMessage = formatTripDetails(route)
                    messages.add(ChatMessage(tripDetailsMessage, isUser = false))
                } else {
                    messages.add(ChatMessage("क्षमा करें, मुझे उस मार्ग के लिए विवरण नहीं मिल सका। कृपया सटीक मार्ग का नाम प्रदान करें।", isUser = false))
                }
            }
        }
    }

    private fun extractRouteNameFromSentence(userMessage: String): String {
        val patterns = listOf(
            // More specific patterns
            """what is the route for\s+(.*?)(?:\?|\.)?$""",
            """tell me about route\s+(.*?)(?:\?|\.)?$""",
            """(.*?)\s+route details(?:\?|\.)?$""",
            """(.*?)\s+route(?:\?|\.)?$""", // e.g., "Gate no. 5 to SOICT route"

            // Existing patterns
            """(?:route info for|info for|show me|route for|trip details for)\s+(.*?)(?:\?|\.)?$""",

            // Fallback to capture entire message if no specific prefix
            """(.*?)(?:\?|\.)?$"""
        )
        for (pattern in patterns) {
            val regex = pattern.toRegex(RegexOption.IGNORE_CASE)
            val match = regex.find(userMessage)
            val extracted = match?.groups?.get(1)?.value?.trim()
            if (!extracted.isNullOrBlank()) {
                return extracted
            }
        }
        return userMessage.trim() // Fallback to entire message if nothing extracted
    }

    private fun formatTripDetails(route: Route): String {
        val stopsFormatted = route.stops.mapIndexed { index, stop ->
            """    ${index}
    "${stop}"
    (string)"""
        }.joinToString("\n\n")

        return """routeName
"${route.routeName}"
(string)

stops
(array)

${stopsFormatted}"""
    }
}