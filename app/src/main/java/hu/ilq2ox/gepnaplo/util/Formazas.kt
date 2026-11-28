package hu.ilq2ox.gepnaplo.util

import android.content.Context
import hu.ilq2ox.gepnaplo.R
import hu.ilq2ox.gepnaplo.data.GepAllapot
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

/** Szám-, pénz- és dátumformázás magyar szokás szerint (pl. "12 500 Ft"). */
object Formazas {

    private val magyar: Locale = Locale.forLanguageTag("hu-HU")

    fun szam(ertek: Long): String = NumberFormat.getIntegerInstance(magyar).format(ertek)

    fun szam(ertek: Int): String = szam(ertek.toLong())

    fun forint(osszeg: Long): String = "${szam(osszeg)} Ft"

    /** honap: 1–12 (a Calendar/DatePicker 0–11-et használ, a hívónak kell +1-et adnia). */
    fun isoDatum(ev: Int, honap: Int, nap: Int): String =
        String.format(Locale.ROOT, "%04d-%02d-%02d", ev, honap, nap)

    // java.time.LocalDate csak API 26-tól van, a minSdk viszont 24, ezért Calendar
    fun maiDatum(): String {
        val c = Calendar.getInstance()
        return isoDatum(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
    }

    /** "2026-11-28" -> "2026.11.28." */
    fun megjelenitettDatum(iso: String): String = iso.replace('-', '.') + "."

    /** A szerviz-állapot szövege a gép kártyájához és a karbantartás-képernyő fejlécéhez. */
    fun szervizSzoveg(context: Context, allapot: GepAllapot): String {
        val kovetkezo = allapot.kovetkezoSzervizOra
        val hatra = allapot.hatralevoOra()
        return when {
            kovetkezo == null || hatra == null -> context.getString(R.string.szerviz_nincs_adat)
            hatra < 0 -> context.getString(R.string.szerviz_lejart, szam(-hatra))
            else -> context.getString(R.string.szerviz_hatra, szam(kovetkezo), szam(hatra))
        }
    }
}
