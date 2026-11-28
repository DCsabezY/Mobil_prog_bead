package hu.ilq2ox.gepnaplo.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Egy géphez rögzített karbantartás. Az 1–N kapcsolat "N" oldala.
 *
 * A [gepId] idegen kulcs a [Gep] táblára. Az onDelete = CASCADE miatt egy gép törlésekor
 * az adatbázis magától törli a hozzá tartozó karbantartásokat is.
 * Az index a gep_id oszlopon gyorsítja a "karbantartások egy géphez" lekérdezést
 * (és a Room figyelmeztet is, ha idegen kulcson nincs index).
 */
@Entity(
    tableName = "karbantartas",
    foreignKeys = [
        ForeignKey(
            entity = Gep::class,
            parentColumns = ["gep_id"],
            childColumns = ["gep_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["gep_id"])]
)
data class Karbantartas(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "karbantartas_id") val karbantartasId: Long = 0,

    @ColumnInfo(name = "gep_id") val gepId: Long,

    /** ÉÉÉÉ-HH-NN formátum (pl. 2026-11-28), így szövegként is helyesen rendeződik. */
    @ColumnInfo(name = "datum") val datum: String,

    /** Az üzemóra-állás a karbantartás idején. */
    @ColumnInfo(name = "uzemora") val uzemora: Int,

    @ColumnInfo(name = "leiras") val leiras: String,

    /** Költség forintban, egész számként. */
    @ColumnInfo(name = "koltseg") val koltseg: Int
) : Serializable
