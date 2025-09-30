package com.example.smartlockersystem.ui.profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.example.smartlockersystem.Dialogs.EditFieldDialog
import com.example.smartlockersystem.LoginRegistration.WelcomeActivity
import com.example.smartlockersystem.R
import com.example.smartlockersystem.repository.UserRepository
import com.example.smartlockersystem.serverData.UsernameDto
import com.example.smartlockersystem.serverData.UserRequest
import com.example.smartlockersystem.utils.CurrentUserStore
import kotlinx.coroutines.launch

class SettingsFragment : PreferenceFragmentCompat() {
    private val SYSTEM_ID = "2025b.Eden.Mendler"
    private val userRepo = UserRepository()
    private val profileViewModel: ProfileViewModel by activityViewModels()

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.root_preferences, rootKey)

        findPreference<Preference>("edit_first_name")?.setOnPreferenceClickListener {
            val dialog = EditFieldDialog("edit_first_name")

            dialog.setOnFieldEditedListener { newFirstName ->
                val user = CurrentUserStore.loadUser(requireContext())
                if (user == null) {
                    Toast.makeText(requireContext(), "No logged-in user found", Toast.LENGTH_SHORT).show()
                    return@setOnFieldEditedListener
                }

                user.firstName = newFirstName

                lifecycleScope.launch {
                    try {
                        val requestBody = UserRequest(
                            username = UsernameDto(
                                first = user.firstName,
                                last  = user.lastName
                            ),
                            email  = user.email,
                            avatar = user.avatar,
                            role   = user.role
                        )

                        val response = userRepo.updateUser(SYSTEM_ID, user.email, requestBody)
                        if (response.isSuccessful) {
                            CurrentUserStore.saveUser(requireContext(), user)
                            profileViewModel.refreshFromPrefs()
                            Toast.makeText(requireContext(), "First name updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(),
                                "Server error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            requireContext(),
                            "Update failed: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            dialog.show(parentFragmentManager, "edit_first_name")
            true
        }

        findPreference<Preference>("edit_last_name")?.setOnPreferenceClickListener {
            val dialog = EditFieldDialog("edit_last_name")

            dialog.setOnFieldEditedListener { newLastName ->
                val user = CurrentUserStore.loadUser(requireContext())
                if (user == null) {
                    Toast.makeText(requireContext(), "No logged‑in user found", Toast.LENGTH_SHORT).show()
                    return@setOnFieldEditedListener
                }

                user.lastName = newLastName

                lifecycleScope.launch {
                    try {
                        val requestBody = UserRequest(
                            username = UsernameDto(
                                first = user.firstName,
                                last  = user.lastName
                            ),
                            email  = user.email,
                            avatar = user.avatar,
                            role   = user.role
                        )

                        val response = userRepo.updateUser(SYSTEM_ID, user.email, requestBody)
                        if (response.isSuccessful) {
                            CurrentUserStore.saveUser(requireContext(), user)
                            profileViewModel.refreshFromPrefs()
                            Toast.makeText(requireContext(), "Last name updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(),
                                "Server error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(),
                            "Update failed: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            dialog.show(parentFragmentManager, "edit_last_name")
            true
        }

        findPreference<Preference>("edit_avatar")?.setOnPreferenceClickListener {
            val dialog = EditFieldDialog("edit_avatar")

            dialog.setOnFieldEditedListener { newAvatar ->
                val user = CurrentUserStore.loadUser(requireContext())
                if (user == null) {
                    Toast.makeText(requireContext(), "No logged‑in user found", Toast.LENGTH_SHORT).show()
                    return@setOnFieldEditedListener
                }

                user.avatar = newAvatar

                lifecycleScope.launch {
                    try {
                        val requestBody = UserRequest(
                            username = UsernameDto(
                                first = user.firstName,
                                last  = user.lastName
                            ),
                            email  = user.email,
                            avatar = user.avatar,
                            role   = user.role
                        )

                        val response = userRepo.updateUser(SYSTEM_ID, user.email, requestBody)
                        if (response.isSuccessful) {
                            CurrentUserStore.saveUser(requireContext(), user)
                            profileViewModel.refreshFromPrefs()
                            Toast.makeText(requireContext(), "Avatar updated", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(requireContext(),
                                "Server error: ${response.code()}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(),
                            "Update failed: ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }

            dialog.show(parentFragmentManager, "edit_avatar")
            true
        }

        findPreference<Preference>("logout")?.setOnPreferenceClickListener {
            showLogoutConfirmationDialog()
            true
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to log out?")
            .setPositiveButton("Logout") { _, _ ->
               val intent = Intent(requireContext(), WelcomeActivity::class.java).apply {
                   flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
               }
               startActivity(intent)
                activity?.finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}