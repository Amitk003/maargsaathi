package com.techmania.maargdarshak.users.ui.screen.chatbot

import com.google.firebase.firestore.FirebaseFirestore
import com.techmania.maargdarshak.data.model.Route
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatbotRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    suspend fun getRouteDetails(routeName: String): Route? {
        return try {
            val querySnapshot = firestore.collection("routes")
                .whereEqualTo("routeName", routeName)
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                querySnapshot.documents.first().toObject(Route::class.java)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
