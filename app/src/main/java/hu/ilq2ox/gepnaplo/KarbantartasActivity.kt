package hu.ilq2ox.gepnaplo

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.room.withTransaction
import com.google.android.material.snackbar.Snackbar
import hu.ilq2ox.gepnaplo.adapter.KarbantartasAdapter
import hu.ilq2ox.gepnaplo.data.AppDatabase
import hu.ilq2ox.gepnaplo.data.Karbantartas
import hu.ilq2ox.gepnaplo.databinding.ActivityKarbantartasBinding
import hu.ilq2ox.gepnaplo.dialog.KarbantartasDialog
import hu.ilq2ox.gepnaplo.touch.TouchHelperCallback
import hu.ilq2ox.gepnaplo.util.Formazas
import hu.ilq2ox.gepnaplo.util.applySystemBarInsets
import kotlinx.coroutines.launch

/**
 * Egy gép karbantartásai. Fent egy összesítő kártya (típus, üzemóra, szerviz, összköltség),
 * alatta a lista teljes CRUD-dal. Az átrendezés itt ki van kapcsolva, mert a lista
 * dátum szerint rendezett.
 */
class KarbantartasActivity : AppCompatActivity(),
    KarbantartasDialog.KarbantartasHandler, KarbantartasAdapter.Listener {

    companion object {
        private const val EXTRA_GEP_ID = "hu.ilq2ox.gepnaplo.EXTRA_GEP_ID"

        /** Így az indító oldalnak nem kell tudnia az extra kulcsának nevét. */
        fun newIntent(context: Context, gepId: Long): Intent =
            Intent(context, KarbantartasActivity::class.java).putExtra(EXTRA_GEP_ID, gepId)
    }

    private lateinit var binding: ActivityKarbantartasBinding
    private lateinit var adapter: KarbantartasAdapter
    private val db by lazy { AppDatabase.getInstance(this) }

    private var gepId: Long = -1L

    /** A gép jelenlegi üzemórája; ezzel töltjük ki előre az új karbantartás űrlapját. */
    private var aktualisUzemora = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        binding = ActivityKarbantartasBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets(binding.root, binding.appBar)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        gepId = intent.getLongExtra(EXTRA_GEP_ID, -1L)
        if (gepId == -1L) {
            finish()
            return
        }

        adapter = KarbantartasAdapter(this)
        binding.recyclerKarbantartasok.adapter = adapter
        ItemTouchHelper(TouchHelperCallback(adapter, dragEnabled = false))
            .attachToRecyclerView(binding.recyclerKarbantartasok)

        binding.fab.setOnClickListener {
            KarbantartasDialog.newInstance(gepId, null, aktualisUzemora)
                .show(supportFragmentManager, KarbantartasDialog.TAG)
        }

        lifecycleScope.launch { reloadAll() }
    }

    /** Vissza nyíl a toolbaron: egyszerűen bezárjuk, így visszakerülünk a főlistára. */
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private suspend fun reloadAll() {
        refreshHeader()
        adapter.setItems(db.karbantartasDao().getForGep(gepId))
        updateEmptyView()
    }

    /** Az összesítő kártya frissítése (minden módosítás után, mert a szerviz-állapot változhat). */
    private suspend fun refreshHeader() {
        val allapot = db.gepDao().getWithStatus(gepId)
        if (allapot == null) {
            // Közben törölték a gépet
            finish()
            return
        }
        val osszKoltseg = db.karbantartasDao().getTotalCost(gepId)
        val esedekes = allapot.szervizEsedekes()
        aktualisUzemora = allapot.gep.uzemora
        supportActionBar?.title = allapot.gep.nev

        with(binding) {
            tvFejlecTipus.text = allapot.gep.tipus
            tvFejlecUzemora.text =
                getString(R.string.uzemora_ertek, Formazas.szam(allapot.gep.uzemora))
            tvFejlecSzerviz.text = Formazas.szervizSzoveg(this@KarbantartasActivity, allapot)
            tvFejlecSzerviz.setTypeface(null, if (esedekes) Typeface.BOLD else Typeface.NORMAL)
            ivFejlecFigyelmeztetes.isVisible = esedekes
            tvFejlecKoltseg.text = getString(R.string.ossz_koltseg, Formazas.forint(osszKoltseg))
            cardFejlec.setCardBackgroundColor(
                ContextCompat.getColor(
                    this@KarbantartasActivity,
                    if (esedekes) R.color.kartya_figyelmeztetes else R.color.kartya_normal
                )
            )
        }
    }

    private fun updateEmptyView() {
        binding.tvUres.isVisible = adapter.itemCount == 0
    }

    // --- KarbantartasDialog.KarbantartasHandler ---

    /**
     * Tranzakcióban: a karbantartás mentése és a gép üzemórájának felhúzása vagy együtt
     * sikerül, vagy egyik sem.
     */
    override fun karbantartasCreated(karbantartas: Karbantartas) {
        lifecycleScope.launch {
            db.withTransaction {
                db.karbantartasDao().insert(karbantartas)
                db.gepDao().raiseOperatingHours(karbantartas.gepId, karbantartas.uzemora)
            }
            // Újratöltjük, mert a dátum szerinti rendezésben bárhová kerülhet
            reloadAll()
        }
    }

    override fun karbantartasUpdated(karbantartas: Karbantartas) {
        lifecycleScope.launch {
            db.withTransaction {
                db.karbantartasDao().update(karbantartas)
                db.gepDao().raiseOperatingHours(karbantartas.gepId, karbantartas.uzemora)
            }
            reloadAll()
        }
    }

    // --- KarbantartasAdapter.Listener ---

    override fun onEditClicked(karbantartas: Karbantartas) {
        KarbantartasDialog.newInstance(gepId, karbantartas, aktualisUzemora)
            .show(supportFragmentManager, KarbantartasDialog.TAG)
    }

    /** Azonnal törlünk (mint a mintában), de egy Snackbarral visszavonható. */
    override fun onDeleteRequested(karbantartas: Karbantartas) {
        lifecycleScope.launch {
            db.karbantartasDao().delete(karbantartas)
            adapter.removeItem(karbantartas.karbantartasId)
            refreshHeader()
            updateEmptyView()

            Snackbar.make(binding.tartalom, R.string.karbantartas_torolve, Snackbar.LENGTH_LONG)
                .setAction(R.string.visszavonas) {
                    lifecycleScope.launch {
                        // Ugyanazzal az id-val szúrjuk vissza, így pontosan az eredeti sor tér vissza
                        db.karbantartasDao().insert(karbantartas)
                        reloadAll()
                    }
                }
                .show()
        }
    }
}
