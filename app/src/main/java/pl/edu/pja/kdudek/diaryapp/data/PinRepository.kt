package pl.edu.pja.kdudek.diaryapp.data

interface PinRepository {
    fun isPinSet(): Boolean
    fun verifyPin(pin: String): Boolean
    fun savePin(pin: String)
    fun clearPin()
}
