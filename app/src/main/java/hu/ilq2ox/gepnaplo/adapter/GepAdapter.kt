package hu.ilq2ox.gepnaplo.adapter

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import hu.ilq2ox.gepnaplo.R
import hu.ilq2ox.gepnaplo.data.Gep
import hu.ilq2ox.gepnaplo.data.GepAllapot
import hu.ilq2ox.gepnaplo.databinding.RowGepBinding
import hu.ilq2ox.gepnaplo.touch.TouchHelperAdapter
import hu.ilq2ox.gepnaplo.util.Formazas
import java.util.Collections

/**
 * A gépek főlistája. Az adapter nem nyúl közvetlenül az adatbázishoz (a mintában igen):
 * minden műveletet a [Listener]-en keresztül az Activity-nek jelez, az menti az adatbázisba,
 * és utána frissíti az adaptert. Így egy helyen van az adatbázis-kezelés.
 */
class GepAdapter(
    private val listener: Listener
) : RecyclerView.Adapter<GepAdapter.ViewHolder>(), TouchHelperAdapter {

    interface Listener {
        fun onGepClicked(allapot: GepAllapot)
        fun onEditClicked(gep: Gep)
        fun onDeleteRequested(allapot: GepAllapot, position: Int)
        fun onOrderChanged(gepek: List<Gep>)
    }

    private val items = mutableListOf<GepAllapot>()
    private var orderChanged = false

    @SuppressLint("NotifyDataSetChanged")
    fun setItems(newItems: List<GepAllapot>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun addItem(item: GepAllapot) {
        items.add(item)
        notifyItemInserted(items.lastIndex)
    }

    /** Azonosító alapján keressük meg (a minta indexOf-ja módosított objektumnál -1-et adhat). */
    fun updateItem(item: GepAllapot) {
        val idx = indexOfGep(item.gep.gepId)
        if (idx != -1) {
            items[idx] = item
            notifyItemChanged(idx)
        }
    }

    fun removeItem(gepId: Long) {
        val idx = indexOfGep(gepId)
        if (idx != -1) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }

    /** Ha a törlést visszavonták, az oldalra húzott kártyát visszarajzoljuk. */
    fun restoreItem(position: Int) = notifyItemChanged(position)

    private fun indexOfGep(gepId: Long) = items.indexOfFirst { it.gep.gepId == gepId }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = RowGepBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = ViewHolder(binding)

        // A kattintáskezelőket egyszer, itt állítjuk be, és mindig az AKTUÁLIS pozíciót kérdezzük le.
        // (A mintában a checkbox-kezelő a bind-kori position-t használta, ami törlés vagy
        // átrendezés után már rossz elemre mutathat.)
        binding.root.setOnClickListener {
            holder.currentItem()?.let { listener.onGepClicked(it) }
        }
        binding.btnSzerkesztes.setOnClickListener {
            holder.currentItem()?.let { listener.onEditClicked(it.gep) }
        }
        binding.btnTorles.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos != RecyclerView.NO_POSITION) listener.onDeleteRequested(items[pos], pos)
        }
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val allapot = items[position]
        val gep = allapot.gep
        val context = holder.itemView.context
        val esedekes = allapot.szervizEsedekes()

        with(holder.binding) {
            tvNev.text = gep.nev
            tvTipus.text = gep.tipus
            tvUzemora.text = context.getString(R.string.uzemora_ertek, Formazas.szam(gep.uzemora))
            tvKarbantartasok.text =
                context.getString(R.string.karbantartasok_szama, allapot.karbantartasokSzama)

            // Kiemelés, ha 50 üzemórán belül esedékes (vagy lejárt) a szerviz
            tvSzerviz.text = Formazas.szervizSzoveg(context, allapot)
            tvSzerviz.setTypeface(null, if (esedekes) Typeface.BOLD else Typeface.NORMAL)
            ivFigyelmeztetes.isVisible = esedekes
            cardGep.setCardBackgroundColor(
                ContextCompat.getColor(
                    context,
                    if (esedekes) R.color.kartya_figyelmeztetes else R.color.kartya_normal
                )
            )
        }
    }

    override fun onItemDismissed(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        listener.onDeleteRequested(items[position], position)
    }

    override fun onItemMoved(fromPosition: Int, toPosition: Int) {
        if (fromPosition == RecyclerView.NO_POSITION || toPosition == RecyclerView.NO_POSITION) return
        Collections.swap(items, fromPosition, toPosition)
        notifyItemMoved(fromPosition, toPosition)
        orderChanged = true
    }

    /**
     * Az elem elengedésekor, ha változott a sorrend, minden gépnek beállítjuk az új
     * sorrend-értékét, és szólunk az Activity-nek, hogy mentse az adatbázisba.
     */
    override fun onInteractionFinished() {
        if (!orderChanged) return
        orderChanged = false
        for (i in items.indices) {
            items[i] = items[i].copy(gep = items[i].gep.copy(sorrend = i))
        }
        listener.onOrderChanged(items.map { it.gep })
    }

    inner class ViewHolder(val binding: RowGepBinding) : RecyclerView.ViewHolder(binding.root) {
        fun currentItem(): GepAllapot? {
            val pos = bindingAdapterPosition
            return if (pos == RecyclerView.NO_POSITION) null else items[pos]
        }
    }
}
