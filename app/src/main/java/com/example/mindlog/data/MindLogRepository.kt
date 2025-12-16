package com.example.mindlog.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object MindLogRepository {
    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("entries")

    // Guardar en la nube
    fun addEntry(entry: Entry) {
        collection.document(entry.id.toString()).set(entry)
            .addOnSuccessListener { Log.d("Firebase", "Guardado con éxito") }
            .addOnFailureListener { e -> Log.e("Firebase", "Error al guardar", e) }
    }

    fun listenToEntries(onUpdate: (List<Entry>) -> Unit) {
        collection
            .orderBy("id", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("Firebase", "Error escuchando datos", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val entries = snapshot.toObjects(Entry::class.java)
                    onUpdate(entries)
                }
            }
    }

    fun getAllEntries() {
    }
}