package hu.ilq2ox.gepnaplo.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Egy mezőgazdasági gép (traktor, kombájn, pótkocsi…). Az 1–N kapcsolat "1" oldala:
 * egy géphez több [Karbantartas] tartozhat.
 *
 * Serializable, mert szerkesztéskor Bundle-ben adjuk át a dialógusnak (mint a mintában).
 */
@Entity(tableName = "gep")
data class Gep(
    // 0 = még nincs elmentve; beszúráskor a Room generál azonosítót
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "gep_id") val gepId: Long = 0,

    @ColumnInfo(name = "nev") val nev: String,

    @ColumnInfo(name = "tipus") val tipus: String,

    /** A gép jelenlegi üzemóra-állása. */
    @ColumnInfo(name = "uzemora") val uzemora: Int,

    /** Hány üzemóránként esedékes a szerviz (pl. 250). Ebből számoljuk a figyelmeztetést. */
    @ColumnInfo(name = "szerviz_intervallum") val szervizIntervallum: Int,

    /**
     * A lista sorrendje. A mintában az áthúzásos átrendezés csak a memóriában történt meg,
     * újraindítás után elveszett; itt az adatbázisba is elmentjük.
     */
    @ColumnInfo(name = "sorrend") val sorrend: Int = 0
) : Serializable
