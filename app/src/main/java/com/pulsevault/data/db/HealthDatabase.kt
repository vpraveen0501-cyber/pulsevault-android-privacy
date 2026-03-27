package com.pulsevault.data.db

import android.content.Context
import androidx.room.*
import net.sqlcipher.database.SupportFactory

@Database(entities = [HeartRateLog::class, StepLog::class], version = 1)
abstract class HealthDatabase : RoomDatabase() {
    abstract fun healthDao(): HealthDao

    companion object {
        @Volatile
        private var INSTANCE: HealthDatabase? = null
        private var currentPassphraseHash: Int? = null

        fun getInstance(context: Context, passphrase: ByteArray): HealthDatabase {
            val passHash = passphrase.contentHashCode()
            val current = INSTANCE
            if (current != null && currentPassphraseHash == passHash) {
                return current
            }
            return synchronized(this) {
                if (INSTANCE != null && currentPassphraseHash != passHash) {
                    INSTANCE?.close()
                    INSTANCE = null
                }
                INSTANCE ?: run {
                    val factory = SupportFactory(passphrase)
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        HealthDatabase::class.java,
                        "health_vault.db"
                    ).openHelperFactory(factory).build()
                    INSTANCE = instance
                    currentPassphraseHash = passHash
                    instance
                }
            }
        }
    }
}
