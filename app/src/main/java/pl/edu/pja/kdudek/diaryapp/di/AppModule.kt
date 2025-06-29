package pl.edu.pja.kdudek.diaryapp.di

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepositoryImpl
import pl.edu.pja.kdudek.diaryapp.data.PinRepository
import pl.edu.pja.kdudek.diaryapp.data.PinRepositoryImpl
import pl.edu.pja.kdudek.diaryapp.util.GeofenceManager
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
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }

    @Provides
    @Singleton
    fun provideDiaryRepository(
        db: FirebaseFirestore,
        storage: FirebaseStorage
    ): DiaryRepository {
        return DiaryRepositoryImpl(db, storage)
    }

    @Provides
    @Singleton
    fun providePinRepository(@ApplicationContext context: Context): PinRepository {
        return PinRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideGeofenceManager(
        @ApplicationContext ctx: Context,
        repo: DiaryRepository
    ) = GeofenceManager(ctx, repo)
}
