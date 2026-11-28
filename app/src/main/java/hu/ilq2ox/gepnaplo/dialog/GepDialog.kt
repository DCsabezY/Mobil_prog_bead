package hu.ilq2ox.gepnaplo.dialog

import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.ilq2ox.gepnaplo.R
import hu.ilq2ox.gepnaplo.data.Gep
import hu.ilq2ox.gepnaplo.databinding.DialogGepBinding
import hu.ilq2ox.gepnaplo.util.serializableCompat

/**
 * Új gép felvétele vagy meglévő szerkesztése. Ha az argumentumban kap egy Gep-et,
 * szerkesztő módban nyílik meg, különben üres űrlappal.
 */
class GepDialog : DialogFragment() {

    /** Az Activity valósítja meg, a dialógus ezen keresztül adja vissza az eredményt. */
    interface GepHandler {
        fun gepCreated(gep: Gep)
        fun gepUpdated(gep: Gep)
    }

    companion object {
        const val TAG = "GepDialog"
        private const val ARG_GEP = "arg_gep"
        private const val ALAP_INTERVALLUM = 250

        fun newInstance(gepToEdit: Gep?): GepDialog = GepDialog().apply {
            arguments = Bundle().apply {
                if (gepToEdit != null) putSerializable(ARG_GEP, gepToEdit)
            }
        }
    }

    private lateinit var handler: GepHandler
    private var _binding: DialogGepBinding? = null
    private val binding get() = _binding!!

    /** null = új gép, különben a szerkesztett gép eredeti állapota. */
    private val gepToEdit: Gep? by lazy { requireArguments().serializableCompat<Gep>(ARG_GEP) }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        handler = context as? GepHandler
            ?: throw IllegalStateException("Az Activity nem valósítja meg a GepHandler interfészt")
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogGepBinding.inflate(requireActivity().layoutInflater)

        // Csak az első megnyitáskor töltjük ki. Képernyő-forgatás után az EditText-ek
        // maguk visszaállítják a beírt szöveget; a minta itt felülírta volna a módosításokat.
        if (savedInstanceState == null) {
            val gep = gepToEdit
            if (gep != null) {
                binding.etNev.setText(gep.nev)
                binding.etTipus.setText(gep.tipus)
                binding.etUzemora.setText(gep.uzemora.toString())
                binding.etIntervallum.setText(gep.szervizIntervallum.toString())
            } else {
                binding.etIntervallum.setText(ALAP_INTERVALLUM.toString())
            }
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (gepToEdit == null) R.string.uj_gep else R.string.gep_szerkesztese)
            .setView(binding.root)
            // null listener: a gombot alább kézzel kezeljük, hogy hibás adatnál ne záródjon be
            .setPositiveButton(R.string.mentes, null)
            .setNegativeButton(R.string.megse, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                if (validateAndSave()) dismiss()
            }
        }
        return dialog
    }

    /** Ellenőrzi a mezőket; ha minden rendben, továbbadja az eredményt és true-val tér vissza. */
    private fun validateAndSave(): Boolean {
        val nev = binding.etNev.text.toString().trim()
        val tipus = binding.etTipus.text.toString().trim()
        // toIntOrNull: hibás vagy üres szövegnél null, nem dob kivételt
        // (a minta numberDecimal mezőt olvasott toInt()-tel, ami "12.5"-nél összeomlott)
        val uzemora = binding.etUzemora.text.toString().toIntOrNull()
        val intervallum = binding.etIntervallum.text.toString().toIntOrNull()

        binding.tilNev.error = if (nev.isEmpty()) getString(R.string.hiba_kotelezo) else null
        binding.tilTipus.error = if (tipus.isEmpty()) getString(R.string.hiba_kotelezo) else null
        binding.tilUzemora.error =
            if (uzemora == null || uzemora < 0) getString(R.string.hiba_szam) else null
        binding.tilIntervallum.error =
            if (intervallum == null || intervallum <= 0) getString(R.string.hiba_pozitiv) else null

        if (nev.isEmpty() || tipus.isEmpty() ||
            uzemora == null || uzemora < 0 ||
            intervallum == null || intervallum <= 0
        ) return false

        val eredeti = gepToEdit
        if (eredeti == null) {
            handler.gepCreated(
                Gep(nev = nev, tipus = tipus, uzemora = uzemora, szervizIntervallum = intervallum)
            )
        } else {
            // copy: az id és a sorrend megmarad, csak a szerkesztett mezők változnak
            handler.gepUpdated(
                eredeti.copy(nev = nev, tipus = tipus, uzemora = uzemora, szervizIntervallum = intervallum)
            )
        }
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
