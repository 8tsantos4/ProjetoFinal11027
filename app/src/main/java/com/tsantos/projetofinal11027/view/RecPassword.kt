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
import com.tsantos.projetofinal11027.databinding.ActivityRecPasswordBinding

class RecPassword : AppCompatActivity() {

    private val binding by lazy{ ActivityRecPasswordBinding.inflate(layoutInflater) }

    private val auth by lazy{ FirebaseAuth.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnEnviar.setOnClickListener {

            val email = binding.txtEmailRec.text.toString()

            if (email.isEmpty()) {
                Toast.makeText(this, "O campo «email» tem de estar preenchido", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            try {
                auth.sendPasswordResetEmail(email)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Email enviado para recuperação.", Toast.LENGTH_SHORT)
                            .show()
                        val i = Intent(this, Login::class.java)
                        startActivity(i)
                        finish()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
                    }
            } catch (e: Exception) {
                Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        binding.txtLogin.setOnClickListener {
            val i = Intent(this, Login::class.java)
            startActivity(i)
            finish()
        }
    }
}