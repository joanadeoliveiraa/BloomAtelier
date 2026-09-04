package com.example.bloomatelier.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.bloomatelier.databinding.ActivityLoginBinding
import com.example.bloomatelier.utils.SessionManager

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    companion object {
        private const val USERNAME = "admin"
        private const val PASSWORD = "1234"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        // Se já existir uma sessão iniciada, entra diretamente na aplicação.
        if (sessionManager.isLoggedIn()) {
            abrirDashboard()
            return
        }

        binding.btnLogin.setOnClickListener {

            val username = binding.edtUsername.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()

            if (username.isEmpty()) {
                binding.edtUsername.error = "Introduza o utilizador."
                binding.edtUsername.requestFocus()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.edtPassword.error = "Introduza a palavra-passe."
                binding.edtPassword.requestFocus()
                return@setOnClickListener
            }

            if (username == USERNAME && password == PASSWORD) {

                if (binding.chkRemember.isChecked) {
                    sessionManager.login(username)
                }

                Toast.makeText(
                    this,
                    "Bem-vinda ao Bloom Atelier 🌸",
                    Toast.LENGTH_SHORT
                ).show()

                abrirDashboard()

            } else {

                Toast.makeText(
                    this,
                    "Utilizador ou palavra-passe inválidos.",
                    Toast.LENGTH_SHORT
                ).show()

                binding.edtPassword.text?.clear()
                binding.edtPassword.requestFocus()
            }
        }
    }

    private fun abrirDashboard() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}