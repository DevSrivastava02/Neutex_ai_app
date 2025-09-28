package com.neutexai.app.di





import android.content.Context
import androidx.room.Room
import com.neutexai.app.data.local.NeutexDatabase
import com.neutexai.app.data.local.dao.ConversationDao
import com.neutexai.app.data.local.dao.ChatMessageDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideNeutexDatabase(@ApplicationContext context: Context): NeutexDatabase {
        return NeutexDatabase.getDatabase(context)
    }

    @Provides
    fun provideConversationDao(database: NeutexDatabase): ConversationDao {
        return database.conversationDao()
    }

    @Provides
    fun provideChatMessageDao(database: NeutexDatabase): ChatMessageDao {
        return database.chatMessageDao()
    }
}