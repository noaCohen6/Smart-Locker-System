package com.example.smartlockersystem.ui.rental

import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.example.smartlockersystem.R
import com.example.smartlockersystem.databinding.FragmentCurrentReservationBinding

class CurrentReservationFragment : Fragment() {

    private var _binding: FragmentCurrentReservationBinding? = null
    private val binding get() = _binding!!
    private var nfcAdapter: NfcAdapter? = null
    private lateinit var viewModel: CurrentReservationViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        viewModel = ViewModelProvider(requireActivity())
            .get(CurrentReservationViewModel::class.java)

        _binding = FragmentCurrentReservationBinding
            .inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.eventToast.observe(viewLifecycleOwner) { msg ->
            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            // disable reader mode now that it’s done
            nfcAdapter?.disableReaderMode(requireActivity())
        }

        viewModel.currentReservation.observe(viewLifecycleOwner) { ui ->
            if (ui == null) {
                // No reservation
                binding.noReservationGroup.visibility = View.VISIBLE
                binding.reservationGroup.visibility   = View.GONE

            } else {
                // Show reservation details
                binding.noReservationGroup.visibility = View.GONE
                binding.reservationGroup.visibility   = View.VISIBLE

                val res = ui.data

                binding.lockerBlockName.text    = res.blockName
                binding.lockerBlockAddress.text = res.address

                binding.reservationDate.text     = "Date: ${res.reservationDate}"
                binding.reservationTime.text     = "Time: ${res.reservationTime}"
                binding.reservationDuration.text = "Duration: ${res.duration}"

                binding.lockerSize.text   = "Size: ${res.lockerSize}"
                binding.lockerNumber.text = "Locker number: ${res.lockerNumber}"

                when (ui.status) {
                    "reserved" -> {
                        binding.timerTextView.visibility = View.VISIBLE
                        viewModel.timeLeftMillis.observe(viewLifecycleOwner) { ms ->
                            val minutes = ms / 1000 / 60
                            val seconds = (ms / 1000) % 60
                            binding.timerTextView.text =
                                "%02d:%02d".format(minutes, seconds)
                        }
                        binding.buttonArrived.visibility = View.VISIBLE
                        binding.buttonCancel  .visibility = View.VISIBLE
                        binding.buttonFinish  .visibility = View.GONE
                        binding.buttonScanNfc.visibility = View.GONE
                    }

                    "active" -> {
                        binding.timerTextView.visibility = View.GONE
                        binding.buttonArrived.visibility = View.GONE
                        binding.buttonCancel  .visibility = View.GONE
                        binding.buttonFinish  .visibility = View.VISIBLE
                        binding.buttonScanNfc.visibility = View.VISIBLE
                    }

                    else -> {
                        binding.timerTextView.visibility = View.GONE
                        binding.buttonArrived.visibility = View.GONE
                        binding.buttonCancel  .visibility = View.GONE
                        binding.buttonFinish  .visibility = View.GONE
                        binding.buttonScanNfc.visibility = View.GONE
                    }
                }
            }
        }

        binding.buttonMakeReservation.setOnClickListener {
            findNavController().navigate(R.id.mapFragment)
        }
        binding.buttonArrived.setOnClickListener {
            viewModel.markArrived()
        }
        binding.buttonFinish.setOnClickListener {
            viewModel.finishReservation()
        }
        binding.buttonCancel.setOnClickListener {
            viewModel.cancelReservation()
        }
        nfcAdapter = NfcAdapter.getDefaultAdapter(requireContext())
        binding.buttonScanNfc.setOnClickListener {
            //The ncf logic here

//            if (nfcAdapter == null) {
//                Toast.makeText(requireContext(), "NFC not supported", Toast.LENGTH_SHORT).show()
//            } else {
//                // turn on reader mode
//                nfcAdapter!!.enableReaderMode(
//                    requireActivity(),
//                    { tag -> handleTagDiscovered(tag) },
//                    NfcAdapter.FLAG_READER_NFC_A or NfcAdapter.FLAG_READER_NFC_V,
//                    null
//                )
//                Toast.makeText(requireContext(), "Bring NFC tag close to scan", Toast.LENGTH_SHORT).show()
//            }
            val lockerId = viewModel.currentReservation.value?.data?.lockerId
                viewModel.changeLockerStatus(lockerId!!)
        }
    }

    private fun handleTagDiscovered(tag: Tag) {
        // assume NDEF text record with lockerId payload
        val ndef = Ndef.get(tag)
        ndef.connect()
        val msg = ndef.ndefMessage
        ndef.close()

        val record = msg.records.firstOrNull()
        val payload = record?.payload ?: return
        // NDEF text payload: skip status byte
        val text = String(payload, 1, payload.size - 1, Charsets.UTF_8)

        requireActivity().runOnUiThread {
            if (text == viewModel.currentReservation.value?.data?.lockerId) {
                viewModel.changeLockerStatus(text)
            } else {
                Toast.makeText(requireContext(), "Wrong locker: $text", Toast.LENGTH_SHORT).show()
            }
        }
    }


    override fun onPause() {
        super.onPause()
        nfcAdapter?.disableReaderMode(requireActivity())
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadReservation()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}