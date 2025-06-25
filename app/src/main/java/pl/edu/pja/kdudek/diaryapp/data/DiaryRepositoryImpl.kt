package pl.edu.pja.kdudek.diaryapp.data

import androidx.core.net.toUri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.util.LogHelper
import javax.inject.Inject

class DiaryRepositoryImpl @Inject constructor(
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage
) : DiaryRepository {

    private companion object {
        const val TAG = "DiaryRepositoryImpl"
        const val COLLECTION_ENTRIES = "entries"
        const val IMAGES_FOLDER = "images"
        const val AUDIO_FOLDER = "audio"
    }

    override suspend fun getAllEntries(): List<DiaryEntry> {
        val snapshot = db.collection(COLLECTION_ENTRIES).get().await()
        val entriesList = snapshot.toObjects(DiaryEntry::class.java)
        return entriesList
    }

    override suspend fun getEntry(id: String): DiaryEntry? {
        val docSnap = db.collection(COLLECTION_ENTRIES).document(id).get().await()
        if (!docSnap.exists()) {
            return null
        }
        val entry = docSnap.toObject(DiaryEntry::class.java)
        return entry
    }

    override suspend fun addEntry(entry: DiaryEntry) {
        val newDocRef = db.collection(COLLECTION_ENTRIES).document()
        val newId = newDocRef.id
        var entryToSave = entry.copy(id = newId)
        entry.photoUri?.let { localPhotoUri ->
            val imageRef = storage.reference.child("$IMAGES_FOLDER/${newId}.jpg")
            imageRef.putFile(localPhotoUri.toUri()).await()
            val downloadUrl = imageRef.downloadUrl.await()
            entryToSave = entryToSave.copy(photoUri = downloadUrl.toString())
        }
        entry.audioUri?.let { localAudioUri ->
            val audioRef = storage.reference.child("$AUDIO_FOLDER/${newId}.m4a")
            audioRef.putFile(localAudioUri.toUri()).await()
            val downloadUrl = audioRef.downloadUrl.await()
            entryToSave = entryToSave.copy(audioUri = downloadUrl.toString())
        }
        newDocRef.set(entryToSave).await()
    }

    override suspend fun updateEntry(entry: DiaryEntry) {
        val docRef = db.collection(COLLECTION_ENTRIES).document(entry.id)
        val existingSnapshot = docRef.get().await()
        val existingEntry = existingSnapshot.toObject(DiaryEntry::class.java)

        var updatedEntry = entry
        if (entry.photoUri == null) {
            existingEntry?.photoUri?.let { url ->
                try {
                    storage.getReferenceFromUrl(url).delete().await()
                } catch (e: Exception) {
                    LogHelper.e(TAG, "Failed to delete old photo", e)
                }
            }
        } else {
            entry.photoUri?.let { photo ->
                if (!photo.startsWith("http")) {
                    val imageRef = storage.reference.child("$IMAGES_FOLDER/${entry.id}.jpg")
                    imageRef.putFile(photo.toUri()).await()
                    val downloadUrl = imageRef.downloadUrl.await()
                    updatedEntry = updatedEntry.copy(photoUri = downloadUrl.toString())
                }
            }
        }
        if (entry.audioUri == null) {
            existingEntry?.audioUri?.let { url ->
                try {
                    storage.getReferenceFromUrl(url).delete().await()
                } catch (e: Exception) {
                    LogHelper.e(TAG, "Failed to delete old audio", e)
                }
            }
        } else {
            entry.audioUri?.let { audio ->
                if (!audio.startsWith("http")) {
                    val audioRef = storage.reference.child("$AUDIO_FOLDER/${entry.id}.m4a")
                    audioRef.putFile(audio.toUri()).await()
                    val downloadUrl = audioRef.downloadUrl.await()
                    updatedEntry = updatedEntry.copy(audioUri = downloadUrl.toString())
                }
            }
        }
        docRef.set(updatedEntry).await()
    }

    override suspend fun deleteEntry(id: String) {
        val docRef = db.collection(COLLECTION_ENTRIES).document(id)
        val snapshot = docRef.get().await()
        if (snapshot.exists()) {
            val entryData = snapshot.toObject(DiaryEntry::class.java)
            entryData?.photoUri?.let { url ->
                try {
                    storage.getReferenceFromUrl(url).delete().await()
                } catch (e: Exception) {
                    LogHelper.e(TAG, "Failed to delete entry photo", e)
                }
            }
            entryData?.audioUri?.let { url ->
                try {
                    storage.getReferenceFromUrl(url).delete().await()
                } catch (e: Exception) {
                    LogHelper.e(TAG, "Failed to delete entry audio", e)
                }
            }
        }
        docRef.delete().await()
    }
}
