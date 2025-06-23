package pl.edu.pja.kdudek.diaryapp.data

import com.google.firebase.firestore.FirebaseFirestore
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import javax.inject.Inject

class DiaryRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore
) : DiaryRepository {

    override suspend fun getAllEntries(): List<DiaryEntry> {
        // TODO: Fetch all diary entries from Firestore (or local cache)
        // e.g., db.collection("entries").get().await().toObjects(DiaryEntry::class.java)
        return emptyList()
    }

    override suspend fun getEntry(id: String): DiaryEntry? {
        // TODO: Fetch a single entry by ID from Firestore
        return null
    }

    override suspend fun addEntry(entry: DiaryEntry) {
        // TODO: Add new entry to Firestore (and upload media to Storage if any)
        // e.g., db.collection("entries").add(entry).await()
    }

    override suspend fun updateEntry(entry: DiaryEntry) {
        // TODO: Update existing entry in Firestore by ID
        // e.g., db.collection("entries").document(entry.id).set(entry).await()
    }

    override suspend fun deleteEntry(id: String) {
        // TODO: Delete entry document (and associated media) from Firebase
        // e.g., db.collection("entries").document(id).delete().await()
    }
}