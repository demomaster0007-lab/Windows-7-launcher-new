package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "desktop_icons")
data class IconEntity(
    @PrimaryKey val id: String,
    val name: String,
    val kind: String,
    val appIdName: String? = null,
    val targetPath: String? = null,
    val packageName: String? = null,
    val gridX: Float = 0f,
    val gridY: Float = 0f,
    val inRecycleBin: Boolean = false,
    val isSystem: Boolean = false
)

@Entity(tableName = "virtual_files")
data class VirtualFileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val parentPath: String,
    val isDirectory: Boolean,
    val mimeType: String,
    val content: String,
    val sizeBytes: Long,
    val modifiedAt: Long,
    val externalUri: String? = null,
    val drawableName: String? = null,
    val inRecycleBin: Boolean = false
)

@Entity(tableName = "gadgets")
data class GadgetEntity(
    @PrimaryKey val id: String,
    val typeName: String,
    val xDp: Float,
    val yDp: Float,
    val widthDp: Float,
    val heightDp: Float,
    val noteText: String,
    val cityLabel: String
)

@Entity(tableName = "sticky_notes")
data class StickyNoteEntity(
    @PrimaryKey val id: String,
    val content: String,
    val colorHex: Long,
    val updatedAt: Long
)

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val avatarKey: String,
    val pinHash: String,
    val isActive: Boolean
)

@Entity(tableName = "settings_kv")
data class SettingsKvEntity(
    @PrimaryKey val key: String,
    val value: String
)

/**
 * Added in DB v2 via non-destructive MIGRATION_1_2 so upgrading users keep all
 * existing desktop icons, files, notes, profiles, gadgets, and settings intact.
 */
@Entity(tableName = "app_usage")
data class AppUsageEntity(
    @PrimaryKey val packageName: String,
    val label: String,
    val launchCount: Int = 1,
    val lastLaunchedAt: Long = System.currentTimeMillis()
)

@Dao
interface DesktopDao {
    @Query("SELECT * FROM desktop_icons")
    fun observeIcons(): Flow<List<IconEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIcon(icon: IconEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIcons(icons: List<IconEntity>)

    @Query("DELETE FROM desktop_icons WHERE id = :id")
    suspend fun deleteIcon(id: String)

    @Query("DELETE FROM desktop_icons WHERE inRecycleBin = 1")
    suspend fun emptyRecycledIcons()

    @Query("SELECT * FROM virtual_files ORDER BY isDirectory DESC, name ASC")
    fun observeFiles(): Flow<List<VirtualFileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFile(file: VirtualFileEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFiles(files: List<VirtualFileEntity>)

    @Query("DELETE FROM virtual_files WHERE id = :id")
    suspend fun deleteFile(id: String)

    @Query("DELETE FROM virtual_files WHERE inRecycleBin = 1")
    suspend fun emptyRecycledFiles()

    @Query("SELECT * FROM gadgets")
    fun observeGadgets(): Flow<List<GadgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGadget(gadget: GadgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGadgets(gadgets: List<GadgetEntity>)

    @Query("DELETE FROM gadgets WHERE id = :id")
    suspend fun deleteGadget(id: String)

    @Query("SELECT * FROM sticky_notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<StickyNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: StickyNoteEntity)

    @Query("DELETE FROM sticky_notes WHERE id = :id")
    suspend fun deleteNote(id: String)

    @Query("SELECT * FROM profiles")
    fun observeProfiles(): Flow<List<ProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun deleteProfile(id: String)

    @Query("SELECT * FROM settings_kv")
    fun observeSettings(): Flow<List<SettingsKvEntity>>

    @Query("SELECT * FROM settings_kv WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): SettingsKvEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setSetting(entry: SettingsKvEntity)

    @Query("SELECT * FROM app_usage ORDER BY lastLaunchedAt DESC")
    fun observeAppUsage(): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE packageName = :pkg LIMIT 1")
    suspend fun getAppUsage(pkg: String): AppUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppUsage(entry: AppUsageEntity)
}

@Database(
    entities = [
        IconEntity::class,
        VirtualFileEntity::class,
        GadgetEntity::class,
        StickyNoteEntity::class,
        ProfileEntity::class,
        SettingsKvEntity::class,
        AppUsageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class DesktopDatabase : RoomDatabase() {
    abstract fun desktopDao(): DesktopDao

    companion object {
        @Volatile
        private var INSTANCE: DesktopDatabase? = null

        /**
         * Explicit non-destructive migration preserving 100% of v1 user data on update.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `app_usage` (
                        `packageName` TEXT NOT NULL,
                        `label` TEXT NOT NULL,
                        `launchCount` INTEGER NOT NULL,
                        `lastLaunchedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`packageName`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): DesktopDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DesktopDatabase::class.java,
                    "aero7_desktop.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
