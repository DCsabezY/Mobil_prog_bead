package hu.ilq2ox.gepnaplo

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.ilq2ox.gepnaplo.adapter.GepAdapter
import hu.ilq2ox.gepnaplo.data.AppDatabase
import hu.ilq2ox.gepnaplo.data.Gep
import hu.ilq2ox.gepnaplo.data.GepAllapot
import hu.ilq2ox.gepnaplo.databinding.ActivityMainBinding
import hu.ilq2ox.gepnaplo.dialog.GepDialog
import hu.ilq2ox.gepnaplo.touch.TouchHelperCallback
import hu.ilq2ox.gepnaplo.util.applySystemBarInsets
import kotlinx.coroutines.launch

/**
 * Főképernyő: a gépek listája.
 * - FAB: új gép (GepDialog)
 * - kártyára koppintás: a gép karbantartásai (KarbantartasActivity)
 * - Szerkesztés gomb: GepDialog szerkesztő módban
 * - Törlés gomb vagy oldalra húzás: törlés megerősítéssel
 * - hosszan nyomva fel-le húzás: átrendezés (adatbázisba mentve)
 */
class MainActivity : AppCompatActivity(), GepDialog.GepHandler, GepAdapter.Listener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: GepAdapter
    private val db by lazy { AppDatabase.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        // A zöld toolbar miatt mindig világos ikonok kellenek a status baron
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applySystemBarInsets(binding.root, binding.appBar)
        setSupportActionBar(binding.toolbar)

        adapter = GepAdapter(this)
        binding.recyclerGepek.adapter = adapter
        ItemTouchHelper(TouchHelperCallback(adapter, dragEnabled = true))
            .attachToRecyclerView(binding.recyclerGepek)

        binding.fab.setOnClickListener {
            GepDialog.newInstance(null).show(supportFragmentManager, GepDialog.TAG)
        }
    }

    /**
     * Nem az onCreate-ben, hanem itt töltünk: a karbantartás-képernyőről visszatérve
     * megváltozhatott a karbantartások száma és a szerviz-állapot, ezt így frissítjük.
     */
    override fun onResume() {
        super.onResume()
        loadGepek()
    }

    private fun loadGepek() {
        lifecycleScope.launch {
            adapter.setItems(db.gepDao().getAllWithStatus())
            updateEmptyView()
        }
    }

    private fun updateEmptyView() {
        binding.tvUres.isVisible = adapter.itemCount == 0
    }

    // --- GepDialog.GepHandler ---

    override fun gepCreated(gep: Gep) {
        lifecycleScope.launch {
            val dao = db.gepDao()
            val id = dao.insert(gep.copy(sorrend = dao.getNextOrder()))
            // Visszaolvassuk az állapottal együtt (karbantartások száma, szerviz)
            dao.getWithStatus(id)?.let {
                adapter.addItem(it)
                binding.recyclerGepek.scrollToPosition(adapter.itemCount - 1)
            }
            updateEmptyView()
        }
    }

    override fun gepUpdated(gep: Gep) {
        lifecycleScope.launch {
            db.gepDao().update(gep)
            // Az üzemóra vagy az intervallum változása a szerviz-kiemelést is érinti
            db.gepDao().getWithStatus(gep.gepId)?.let { adapter.updateItem(it) }
        }
    }

    // --- GepAdapter.Listener ---

    override fun onGepClicked(allapot: GepAllapot) {
        startActivity(KarbantartasActivity.newIntent(this, allapot.gep.gepId))
    }

    override fun onEditClicked(gep: Gep) {
        GepDialog.newInstance(gep).show(supportFragmentManager, GepDialog.TAG)
    }

    /**
     * A gép törlése a karbantartásait is törli (CASCADE), ezért itt, a mintától eltérően,
     * megerősítést kérünk. Mégse esetén az oldalra húzott kártya visszaugrik.
     */
    override fun onDeleteRequested(allapot: GepAllapot, position: Int) {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.gep_torles_cim)
            .setMessage(
                getString(R.string.gep_torles_uzenet, allapot.gep.nev, allapot.karbantartasokSzama)
            )
            .setNegativeButton(R.string.megse) { _, _ -> adapter.restoreItem(position) }
            .setOnCancelListener { adapter.restoreItem(position) }
            .setPositiveButton(R.string.torles) { _, _ ->
                lifecycleScope.launch {
                    db.gepDao().delete(allapot.gep)
                    adapter.removeItem(allapot.gep.gepId)
                    updateEmptyView()
                }
            }
            .show()
    }

    override fun onOrderChanged(gepek: List<Gep>) {
        lifecycleScope.launch { db.gepDao().updateAll(gepek) }
    }
}
