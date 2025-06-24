package pl.edu.pja.kdudek.diaryapp.data

import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry

interface DiaryRepository {
    suspend fun getAllEntries(): List<DiaryEntry>
    suspend fun getEntry(id: String): DiaryEntry?
    suspend fun addEntry(entry: DiaryEntry)
    suspend fun updateEntry(entry: DiaryEntry)
    suspend fun deleteEntry(id: String)
}
