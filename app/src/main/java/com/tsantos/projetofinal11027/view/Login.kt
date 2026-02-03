package com.tsantos.projetofinal11027.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.tsantos.projetofinal11027.R
import com.tsantos.projetofinal11027.databinding.ActivityLoginBinding

class Login : AppCompatActivity() {

    private val auth by lazy{ FirebaseAuth.getInstance() }

    private val binding by lazy { ActivityLoginBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.txtRegisto.setOnClickListener {
            val i = Intent(this, RegistoApp::class.java)
            startActivity(i)
        }

        binding.btnEntrar.setOnClickListener {

            try {
                val email = binding.txtEmail.text.toString()
                val senha = binding.txtPass.text.toString()

                if (email.isEmpty() || senha.isEmpty()) {
                    Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                auth.signInWithEmailAndPassword(email, senha)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Login efectuado com sucesso", Toast.LENGTH_SHORT)
                            .show()
                        val i = Intent(this, MainActivity::class.java)
                        startActivity(i)
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } catch (e: Exception) {
                Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        binding.txtRecPass.setOnClickListener {
            val i = Intent(this, RecPassword::class.java)
            startActivity(i)
            finish()
        }
    }
}


