package hu.ilq2ox.gepnaplo.dialog

import android.app.DatePickerDialog
import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import hu.ilq2ox.gepnaplo.R
import hu.ilq2ox.gepnaplo.data.Karbantartas
import hu.ilq2ox.gepnaplo.databinding.DialogKarbantartasBinding
import hu.ilq2ox.gepnaplo.util.Formazas
import hu.ilq2ox.gepnaplo.util.serializableCompat
import java.util.Calendar

/** Új karbantartás felvétele vagy meglévő szerkesztése egy adott géphez. */
class KarbantartasDialog : DialogFragment() {

    interface KarbantartasHandler {
        fun karbantartasCreated(karbantartas: Karbantartas)
        fun karbantartasUpdated(karbantartas: Karbantartas)
    }

    companion object {
        const val TAG = "KarbantartasDialog"
        private const val ARG_GEP_ID = "arg_gep_id"
        private const val ARG_KARBANTARTAS = "arg_karbantartas"
        private const val ARG_ALAP_UZEMORA = "arg_alap_uzemora"

        /**
         * @param alapUzemora új karbantartásnál ezzel töltjük ki az üzemóra mezőt
         *                    (a gép jelenlegi állása), hogy ne kelljen begépelni
         */
        fun newInstance(gepId: Long, toEdit: Karbantartas?, alapUzemora: Int) =
            KarbantartasDialog().apply {
                arguments = Bundle().apply {
                    putLong(ARG_GEP_ID, gepId)
                    putInt(ARG_ALAP_UZEMORA, alapUzemora)
                    if (toEdit != null) putSerializable(ARG_KARBANTARTAS, toEdit)
                }
            }
    }

    private lateinit var handler: KarbantartasHandler
    private var _binding: DialogKarbantartasBinding? = null
    private val binding get() = _binding!!

    private val toEdit: Karbantartas? by lazy {
        requireArguments().serializableCompat<Karbantartas>(ARG_KARBANTARTAS)
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        handler = context as? KarbantartasHandler
            ?: throw IllegalStateException("Az Activity nem valósítja meg a KarbantartasHandler interfészt")
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogKarbantartasBinding.inflate(requireActivity().layoutInflater)

        if (savedInstanceState == null) {
            val k = toEdit
            if (k != null) {
                binding.etDatum.setText(k.datum)
                binding.etUzemora.setText(k.uzemora.toString())
                binding.etLeiras.setText(k.leiras)
                binding.etKoltseg.setText(k.koltseg.toString())
            } else {
                binding.etDatum.setText(Formazas.maiDatum())
                binding.etUzemora.setText(requireArguments().getInt(ARG_ALAP_UZEMORA).toString())
            }
        }

        // A dátum mezőbe nem lehet gépelni (focusable=false a layoutban), kattintásra naptár nyílik
        binding.etDatum.setOnClickListener { showDatePicker() }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (toEdit == null) R.string.uj_karbantartas else R.string.karbantartas_szerkesztese)
            .setView(binding.root)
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

    private fun showDatePicker() {
        // A mezőben lévő dátumról indul a naptár; ha az nem értelmezhető, a mai napról
        val reszek = binding.etDatum.text.toString().split("-").mapNotNull { it.toIntOrNull() }
        val ma = Calendar.getInstance()
        val ev = reszek.getOrNull(0) ?: ma.get(Calendar.YEAR)
        val honap = reszek.getOrNull(1)?.minus(1) ?: ma.get(Calendar.MONTH) // DatePicker: 0–11
        val nap = reszek.getOrNull(2) ?: ma.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(requireContext(), { _, y, m, d ->
            binding.etDatum.setText(Formazas.isoDatum(y, m + 1, d))
            binding.tilDatum.error = null
        }, ev, honap, nap).show()
    }

    private fun validateAndSave(): Boolean {
        val datum = binding.etDatum.text.toString()
        val uzemora = binding.etUzemora.text.toString().toIntOrNull()
        val leiras = binding.etLeiras.text.toString().trim()
        val koltseg = binding.etKoltseg.text.toString().toIntOrNull()

        binding.tilDatum.error = if (datum.isEmpty()) getString(R.string.hiba_kotelezo) else null
        binding.tilUzemora.error =
            if (uzemora == null || uzemora < 0) getString(R.string.hiba_szam) else null
        binding.tilLeiras.error = if (leiras.isEmpty()) getString(R.string.hiba_kotelezo) else null
        binding.tilKoltseg.error =
            if (koltseg == null || koltseg < 0) getString(R.string.hiba_szam) else null

        if (datum.isEmpty() || leiras.isEmpty() ||
            uzemora == null || uzemora < 0 ||
            koltseg == null || koltseg < 0
        ) return false

        val eredeti = toEdit
        if (eredeti == null) {
            handler.karbantartasCreated(
                Karbantartas(
                    gepId = requireArguments().getLong(ARG_GEP_ID),
                    datum = datum,
                    uzemora = uzemora,
                    leiras = leiras,
                    koltseg = koltseg
                )
            )
        } else {
            handler.karbantartasUpdated(
                eredeti.copy(datum = datum, uzemora = uzemora, leiras = leiras, koltseg = koltseg)
            )
        }
        return true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
