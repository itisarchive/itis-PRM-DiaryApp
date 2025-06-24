package pl.edu.pja.kdudek.diaryapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class DiaryEntry(
    val id: String = "",
    val title: String = "",
    val content: String = "",
    val date: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val photoUri: String? = null,
    val audioUri: String? = null
)
