package com.example.smartlockersystem.LoginRegistration

import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.smartlockersystem.databinding.ActivityRegisterBinding
import com.example.smartlockersystem.repository.UserRepository
import com.example.smartlockersystem.serverData.UserRequest
import com.example.smartlockersystem.serverData.UsernameDto

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding

    private val userRepo = UserRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initViews()
    }

    private fun initViews() {
        binding.btnSignUp.setOnClickListener {
            val firstName = binding.firstName.text.toString().trim()
            val lastName  = binding.lastName.text.toString().trim()
            val email     = binding.etEmail.text.toString().trim().lowercase()
            val avatar    = ":)"

            val userNameDto = UsernameDto(
                first = firstName,
                last  = lastName
            )

            val request = UserRequest(
                email    = email,
                role     = "END_USER",
                username = userNameDto,
                avatar   = avatar
            )

            lifecycleScope.launch {
                try {
                    val response = userRepo.registerUser(request)

                    if (response.isSuccessful) {
                        // Registration succeeded
                        Toast.makeText(
                            this@RegisterActivity,
                            "Registration successful",
                            Toast.LENGTH_SHORT
                        ).show()

                        startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                        finish()
                    } else {
                        val code = response.code()
                        val errorBody = response.errorBody()?.string().orEmpty()
                        Toast.makeText(
                            this@RegisterActivity,
                            "Server error $code: $errorBody",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    // Network failure or JSON parsing issue, etc.
                    Toast.makeText(
                        this@RegisterActivity,
                        e.localizedMessage ?: "Unknown error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}