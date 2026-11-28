package hu.ilq2ox.gepnaplo.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import hu.ilq2ox.gepnaplo.R
import hu.ilq2ox.gepnaplo.data.Karbantartas
import hu.ilq2ox.gepnaplo.databinding.RowKarbantartasBinding
import hu.ilq2ox.gepnaplo.touch.TouchHelperAdapter
import hu.ilq2ox.gepnaplo.util.Formazas

/** Egy gép karbantartásainak listája. */
class KarbantartasAdapter(
    private val listener: Listener
) : RecyclerView.Adapter<KarbantartasAdapter.ViewHolder>(), TouchHelperAdapter {

    interface Listener {
        fun onEditClicked(karbantartas: Karbantartas)
        fun onDeleteRequested(karbantartas: Karbantartas)
    }

    private val items = mutableListOf<Karbantartas>()

    @SuppressLint("NotifyDataSetChanged")
    fun setItems(newItems: List<Karbantartas>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    fun removeItem(karbantartasId: Long) {
        val idx = items.indexOfFirst { it.karbantartasId == karbantartasId }
        if (idx != -1) {
            items.removeAt(idx)
            notifyItemRemoved(idx)
        }
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            RowKarbantartasBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val holder = ViewHolder(binding)

        binding.btnSzerkesztes.setOnClickListener {
            holder.currentItem()?.let { listener.onEditClicked(it) }
        }
        binding.btnTorles.setOnClickListener {
            holder.currentItem()?.let { listener.onDeleteRequested(it) }
        }
        return holder
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val k = items[position]
        val context = holder.itemView.context
        with(holder.binding) {
            tvDatum.text = Formazas.megjelenitettDatum(k.datum)
            tvUzemora.text = context.getString(R.string.karbantartas_uzemora, Formazas.szam(k.uzemora))
            tvLeiras.text = k.leiras
            tvKoltseg.text = Formazas.forint(k.koltseg.toLong())
        }
    }

    override fun onItemDismissed(position: Int) {
        if (position == RecyclerView.NO_POSITION) return
        listener.onDeleteRequested(items[position])
    }

    /** Itt ki van kapcsolva az áthúzás (dátum szerint rendezett lista), ezért nincs teendő. */
    override fun onItemMoved(fromPosition: Int, toPosition: Int) = Unit

    inner class ViewHolder(val binding: RowKarbantartasBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun currentItem(): Karbantartas? {
            val pos = bindingAdapterPosition
            return if (pos == RecyclerView.NO_POSITION) null else items[pos]
        }
    }
}
