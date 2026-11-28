package hu.ilq2ox.gepnaplo.touch

/** Ezt valósítják meg az adapterek, hogy az ItemTouchHelper szólni tudjon nekik. */
interface TouchHelperAdapter {

    fun onItemDismissed(position: Int)

    fun onItemMoved(fromPosition: Int, toPosition: Int)

    /** Az áthúzás (vagy bármilyen érintés) véget ért; itt mentjük a sorrendet. */
    fun onInteractionFinished() {}
}
