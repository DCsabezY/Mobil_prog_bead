package hu.ilq2ox.gepnaplo.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

/**
 * A gep tábla műveletei. Minden függvény suspend, ezért a Room háttérszálon futtatja őket;
 * a hívó oldalon coroutine-ból (lifecycleScope.launch) hívjuk, nem kell Thread + runOnUiThread.
 */
@Dao
interface GepDao {

    /**
     * Listázás a szerviz-állapottal együtt (ez az "extra" a feladatban):
     * - LEFT JOIN: azok a gépek is megjelennek, amelyekhez még nincs karbantartás
     * - COUNT: hány karbantartás tartozik a géphez
     * - MAX(k.uzemora) + intervallum: a következő szerviz üzemórája. Ha nincs karbantartás,
     *   a MAX NULL, és NULL + szám is NULL, így a Kotlin oldalon null-t kapunk.
     */
    @Query(
        """
        SELECT g.*,
               COUNT(k.karbantartas_id) AS karbantartasok_szama,
               MAX(k.uzemora) + g.szerviz_intervallum AS kovetkezo_szerviz_ora
        FROM gep AS g
        LEFT JOIN karbantartas AS k ON k.gep_id = g.gep_id
        GROUP BY g.gep_id
        ORDER BY g.sorrend, g.gep_id
        """
    )
    suspend fun getAllWithStatus(): List<GepAllapot>

    /** Ugyanaz, mint fent, csak egyetlen gépre. */
    @Query(
        """
        SELECT g.*,
               COUNT(k.karbantartas_id) AS karbantartasok_szama,
               MAX(k.uzemora) + g.szerviz_intervallum AS kovetkezo_szerviz_ora
        FROM gep AS g
        LEFT JOIN karbantartas AS k ON k.gep_id = g.gep_id
        WHERE g.gep_id = :gepId
        GROUP BY g.gep_id
        """
    )
    suspend fun getWithStatus(gepId: Long): GepAllapot?

    /** Az új gép a lista végére kerül. */
    @Query("SELECT COALESCE(MAX(sorrend), -1) + 1 FROM gep")
    suspend fun getNextOrder(): Int

    @Insert
    suspend fun insert(gep: Gep): Long

    @Update
    suspend fun update(gep: Gep)

    /** Átrendezés után az összes gép új sorrendjét egyszerre mentjük. */
    @Update
    suspend fun updateAll(gepek: List<Gep>)

    /** A karbantartásokat a CASCADE idegen kulcs törli. */
    @Delete
    suspend fun delete(gep: Gep)

    /**
     * Ha egy karbantartást magasabb üzemóránál rögzítünk, mint a gép jelenlegi állása,
     * akkor a gép üzemóráját is felhúzzuk (csökkenteni soha nem csökkentjük).
     */
    @Query("UPDATE gep SET uzemora = :uzemora WHERE gep_id = :gepId AND uzemora < :uzemora")
    suspend fun raiseOperatingHours(gepId: Long, uzemora: Int)
}
