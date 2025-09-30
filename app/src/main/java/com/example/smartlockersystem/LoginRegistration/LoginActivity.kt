package com.example.smartlockersystem.LoginRegistration
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.smartlockersystem.MainActivity
import com.example.smartlockersystem.databinding.ActivityLoginBinding
import com.example.smartlockersystem.models.User
import com.example.smartlockersystem.repository.UserRepository
import com.example.smartlockersystem.serverData.UserResponse
import kotlinx.coroutines.launch
import com.example.smartlockersystem.utils.CurrentUserStore

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val repo = UserRepository()
    private val SYSTEM_ID = "2025b.Eden.Mendler"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initViews()
    }

    private fun initViews() {
        binding.btnSignIn.setOnClickListener {
            val email = binding.email.text.toString().trim().lowercase()
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                try {
                    val response: UserResponse = repo.fetchUser(SYSTEM_ID, email)
                    val user = mapToDomainUser(response)
                    if (user.role != "END_USER") {
                        Toast.makeText(
                            this@LoginActivity,
                            "No such user found.",
                            Toast.LENGTH_LONG
                        ).show()
                        return@launch
                    }
                    // Clear old user
                    CurrentUserStore.clearUser(this@LoginActivity)
                    // Save new user
                    CurrentUserStore.saveUser(this@LoginActivity, user)

                    startActivity(Intent(this@LoginActivity, MainActivity::class.java))
                    finish()
                } catch (e: Exception) {
                    Log.e(
                        this@LoginActivity.toString(),
                        "Login failed: ${e.localizedMessage}",
                    )
                    Toast.makeText(
                        this@LoginActivity,
                        "Login error: ${e.localizedMessage}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
    fun mapToDomainUser(resp: UserResponse): User {
        return User(
            id        = resp.userID.systemId,
            firstName = resp.username.first,
            lastName  = resp.username.last,
            email     = resp.userID.email,
            avatar    = resp.avatar,
            role      = resp.role
        )
    }
}