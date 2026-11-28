package hu.ilq2ox.gepnaplo.data

import androidx.room.ColumnInfo
import androidx.room.Embedded

/**
 * Nem tábla, hanem egy lekérdezés eredménye: a gép adatai plusz a karbantartásaiból
 * számolt értékek (lásd [GepDao.getAllWithStatus]).
 *
 * Az @Embedded azt jelenti, hogy a Gep összes oszlopa (g.*) ebbe a mezőbe kerül.
 */
data class GepAllapot(
    @Embedded val gep: Gep,

    @ColumnInfo(name = "karbantartasok_szama") val karbantartasokSzama: Int,

    /**
     * Melyik üzemóránál esedékes a következő szerviz: utolsó karbantartás üzemórája + intervallum.
     * null, ha a géphez még nincs karbantartás rögzítve (ilyenkor nem figyelmeztetünk).
     */
    @ColumnInfo(name = "kovetkezo_szerviz_ora") val kovetkezoSzervizOra: Int?
) {
    // Ezek függvények, nem property-k, így a Room biztosan nem próbálja oszlopként kezelni őket.

    /** Hány üzemóra van még a szervizig. Negatív, ha már túllépte. */
    fun hatralevoOra(): Int? = kovetkezoSzervizOra?.let { it - gep.uzemora }

    /** Ki kell-e emelni a listában (50 üzemórán belül esedékes, vagy már lejárt). */
    fun szervizEsedekes(): Boolean {
        val hatra = hatralevoOra() ?: return false
        return hatra <= FIGYELMEZTETESI_HATAR_ORA
    }

    companion object {
        const val FIGYELMEZTETESI_HATAR_ORA = 50
    }
}
