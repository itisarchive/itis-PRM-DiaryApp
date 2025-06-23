package pl.edu.pja.kdudek.diaryapp

import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideDiaryRepository(db: FirebaseFirestore): DiaryRepository {
        return DiaryRepositoryImpl(db)
    }
}
