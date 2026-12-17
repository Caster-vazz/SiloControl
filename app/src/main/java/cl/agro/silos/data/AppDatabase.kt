package cl.agro.silos.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Farm::class, Silo::class, Movement::class, Alert::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dao(): SiloDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "silos.db"
            )
                .fallbackToDestructiveMigration() // la caché local se vuelve a descargar del servidor
                .build().also { instance = it }
        }
    }
}

