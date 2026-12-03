package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SaveProfileEntity::class,
        TopicMasteryEntity::class,
        SessionLogEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class NusaDatabase : RoomDatabase() {
    abstract fun nusaDao(): NusaDao

    companion object {
        @Volatile
        private var INSTANCE: NusaDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN petHunger INTEGER NOT NULL DEFAULT 82")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN petHappiness INTEGER NOT NULL DEFAULT 82")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN petEnergy INTEGER NOT NULL DEFAULT 86")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN petCarePoints INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN petLastCareMillis INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN gardenPlotsCsv TEXT NOT NULL DEFAULT 'matahari:1,melati:0,padi:0,jeruk:0,stroberi:0,anggrek:0'")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN harvestBasketCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN totalHarvested INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE save_profiles ADD COLUMN completedEntityIds TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): NusaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    NusaDatabase::class.java,
                    "nusahitung_offline.db"
                )
                    .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
