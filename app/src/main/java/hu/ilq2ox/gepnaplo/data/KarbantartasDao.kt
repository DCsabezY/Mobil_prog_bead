package hu.ilq2ox.gepnaplo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface KarbantartasDao {

    /** Egy gép karbantartásai, a legfrissebb elöl. */
    @Query("SELECT * FROM karbantartas WHERE gep_id = :gepId ORDER BY datum DESC, uzemora DESC")
    suspend fun getForGep(gepId: Long): List<Karbantartas>

    /** Egy gép karbantartásainak összköltsége (0, ha nincs). Long, hogy ne csorduljon túl. */
    @Query("SELECT COALESCE(SUM(koltseg), 0) FROM karbantartas WHERE gep_id = :gepId")
    suspend fun getTotalCost(gepId: Long): Long

    @Insert
    suspend fun insert(karbantartas: Karbantartas): Long

    @Update
    suspend fun update(karbantartas: Karbantartas)

    @Delete
    suspend fun delete(karbantartas: Karbantartas)
}
