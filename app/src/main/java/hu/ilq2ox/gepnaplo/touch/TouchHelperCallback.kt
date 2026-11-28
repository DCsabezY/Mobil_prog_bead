package hu.ilq2ox.gepnaplo.touch

import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView

/**
 * Oldalra húzás = törlés, hosszan nyomva fel-le húzás = átrendezés (mint a mintában).
 * A dragEnabled kapcsolóval az átrendezés kikapcsolható: a karbantartások dátum szerint
 * rendezettek, ott nincs értelme kézzel átrendezni.
 */
class TouchHelperCallback(
    private val adapter: TouchHelperAdapter,
    private val dragEnabled: Boolean
) : ItemTouchHelper.Callback() {

    override fun isLongPressDragEnabled(): Boolean = dragEnabled

    override fun isItemViewSwipeEnabled(): Boolean = true

    override fun getMovementFlags(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder
    ): Int {
        val dragFlags = if (dragEnabled) ItemTouchHelper.UP or ItemTouchHelper.DOWN else 0
        val swipeFlags = ItemTouchHelper.START or ItemTouchHelper.END
        return ItemTouchHelper.Callback.makeMovementFlags(dragFlags, swipeFlags)
    }

    override fun onMove(
        recyclerView: RecyclerView,
        viewHolder: RecyclerView.ViewHolder,
        target: RecyclerView.ViewHolder
    ): Boolean {
        // bindingAdapterPosition: az elavult adapterPosition utódja
        adapter.onItemMoved(viewHolder.bindingAdapterPosition, target.bindingAdapterPosition)
        return true
    }

    override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
        adapter.onItemDismissed(viewHolder.bindingAdapterPosition)
    }

    /** Az ItemTouchHelper ezt hívja, amikor a felhasználó elengedte az elemet. */
    override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
        super.clearView(recyclerView, viewHolder)
        adapter.onInteractionFinished()
    }
}
