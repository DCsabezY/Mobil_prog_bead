package hu.ilq2ox.gepnaplo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Az alkalmazás Room adatbázisa, két táblával (gep, karbantartas).
 *
 * exportSchema = false: nem kérünk séma-JSON exportot (verzióváltásnál/migrációnál lenne hasznos).
 */
@Database(
    entities = [Gep::class, Karbantartas::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun gepDao(): GepDao

    abstract fun karbantartasDao(): KarbantartasDao

    companion object {
        // @Volatile + synchronized: szálbiztos singleton, nem jöhet létre két példány
        // (a mintában ez nem volt szálbiztos)
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gepnaplo.db"
                ).build().also { INSTANCE = it }
            }
    }
}
