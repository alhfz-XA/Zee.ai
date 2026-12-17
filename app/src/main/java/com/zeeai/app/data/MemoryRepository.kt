package com.zeeai.app.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class MemoryRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private fun userMemoriesCollection() =
        auth.currentUser?.uid?.let { uid ->
            firestore.collection("users").document(uid).collection("memories")
        }

    suspend fun getMemories(): List<SavedMemory> {
        val col = userMemoriesCollection() ?: return emptyList()
        val snapshot = col.orderBy("createdAt", Query.Direction.DESCENDING).get().await()
        return snapshot.documents.mapNotNull { doc ->
            val fact = doc.getString("fact") ?: return@mapNotNull null
            val createdAt = doc.getLong("createdAt") ?: 0L
            SavedMemory(id = doc.id, fact = fact, createdAt = createdAt)
        }
    }

    suspend fun saveMemories(facts: List<String>) {
        val col = userMemoriesCollection() ?: return
        val existing = getMemories().map { it.fact.lowercase() }.toSet()
        facts.forEach { fact ->
            val clean = fact.trim()
            if (clean.isNotEmpty() && clean.lowercase() !in existing) {
                col.add(mapOf("fact" to clean, "createdAt" to System.currentTimeMillis())).await()
            }
        }
    }

    suspend fun deleteMemory(memoryId: String) {
        val col = userMemoriesCollection() ?: return
        col.document(memoryId).delete().await()
    }
}
