package hu.ilq2ox.gepnaplo.util

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import java.io.Serializable

/**
 * A Bundle.getSerializable(key) API 33-tól elavult; az új, típusos változat API 33-on még hibás
 * volt, ezért csak 34-től (UPSIDE_DOWN_CAKE) használjuk.
 */
inline fun <reified T : Serializable> Bundle.serializableCompat(key: String): T? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        getSerializable(key, T::class.java)
    } else {
        @Suppress("DEPRECATION")
        getSerializable(key) as? T
    }

/**
 * Edge-to-edge kezelés: targetSdk 35 felett az app a rendszersávok (status bar, navigációs sáv)
 * alá rajzol. Az AppBarLayout kap felső paddinget (így a zöld háttér a status bar mögé is benyúlik),
 * a gyökér-nézet pedig oldalsó és alsó paddinget, hogy semmi ne kerüljön a navigációs sáv alá.
 */
fun applySystemBarInsets(root: View, appBar: View) {
    val appBarTop = appBar.paddingTop
    val rootLeft = root.paddingLeft
    val rootRight = root.paddingRight
    val rootBottom = root.paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
        val bars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
        )
        appBar.updatePadding(top = appBarTop + bars.top)
        root.updatePadding(
            left = rootLeft + bars.left,
            right = rootRight + bars.right,
            bottom = rootBottom + bars.bottom
        )
        WindowInsetsCompat.CONSUMED
    }
}
