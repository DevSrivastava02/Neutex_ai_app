package com.neutexai.app.data.local

// Location: app/src/main/java/com/neutexai/app/data/local/NeutexDatabase.kt



import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.neutexai.app.data.local.dao.ConversationDao
import com.neutexai.app.data.local.dao.ChatMessageDao
import com.neutexai.app.data.local.entities.ConversationEntity
import com.neutexai.app.data.local.entities.ChatMessageEntity

@Database(
    entities = [
        ConversationEntity::class,
        ChatMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NeutexDatabase : RoomDatabase() {

    abstract fun conversationDao(): ConversationDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: NeutexDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create conversations table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS conversations (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        timestamp INTEGER NOT NULL,
                        preview TEXT NOT NULL,
                        messageCount INTEGER NOT NULL,
                        isArchived INTEGER NOT NULL DEFAULT 0
                    )
                """)

                // Create chat_messages table
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS chat_messages (
                        id TEXT NOT NULL PRIMARY KEY,
                        content TEXT NOT NULL,
                        isFromUser INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        conversationId TEXT NOT NULL,
                        FOREIGN KEY(conversationId) REFERENCES conversations(id) ON DELETE CASCADE
                    )
                """)

                // Create index for conversationId
                database.execSQL("""
                    CREATE INDEX IF NOT EXISTS index_chat_messages_conversationId 
                    ON chat_messages(conversationId)
                """)
            }
        }

        fun getDatabase(context: Context): NeutexDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NeutexDatabase::class.java,
                    "neutex_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}