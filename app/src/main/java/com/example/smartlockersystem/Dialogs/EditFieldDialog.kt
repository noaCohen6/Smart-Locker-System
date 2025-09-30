package com.example.smartlockersystem.Dialogs

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.example.smartlockersystem.databinding.DialogEditFieldBinding

class EditFieldDialog(private val field: String) : DialogFragment(){
    private var onFieldSavedListener: ((String) -> Unit)? = null
    private lateinit var binding: DialogEditFieldBinding

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        binding = DialogEditFieldBinding.inflate(layoutInflater)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Enter $field")
            .setView(binding.root)
            .setPositiveButton("Save", null)
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .create()

        dialog.setOnShowListener {
            val saveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            saveButton.setOnClickListener {
                if(field == "address of the event"){
                    val userAddress = binding.editTextField.text.toString().trim()
                    if(userAddress.isNotEmpty()){
                        onFieldSavedListener?.invoke(userAddress)
                        dialog.dismiss()
                    } else {
                        Toast.makeText(context, "Please enter a valid address", Toast.LENGTH_SHORT).show()
                    }
                } else saveField(dialog)
            }
        }

        return dialog
    }

    fun setOnFieldEditedListener(listener: (String) -> Unit) {
        this.onFieldSavedListener = listener
    }


    private fun saveField(dialog: AlertDialog) {
        val newValue = binding.editTextField.text.toString().trim()
        if (newValue.isNotEmpty()) {
            onFieldSavedListener?.invoke(newValue)
            dialog.dismiss()
        } else {
            Toast.makeText(context, "Please enter a valid value", Toast.LENGTH_SHORT).show()
        }
    }
}