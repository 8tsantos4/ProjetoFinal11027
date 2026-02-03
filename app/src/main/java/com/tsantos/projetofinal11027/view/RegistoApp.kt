package com.tsantos.projetofinal11027.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tsantos.projetofinal11027.R
import com.tsantos.projetofinal11027.databinding.ActivityRegistoAppBinding

class RegistoApp : AppCompatActivity() {

    private val binding by lazy{ ActivityRegistoAppBinding.inflate(layoutInflater) }

    private val auth by lazy{ FirebaseAuth.getInstance() }

    private val db by lazy { FirebaseFirestore.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.btnRegistarApp.setOnClickListener {
            val email = binding.txtEmailRegisto.text.toString()
            val password = binding.txtPassRegisto.text.toString()
            val passwordConfirm = binding.txtPassValidacao.text.toString()

            if (password == passwordConfirm) {
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Registado com sucesso", Toast.LENGTH_SHORT).show()
                        auth.currentUser?.sendEmailVerification()
                        finish()
                    }

                    .addOnFailureListener {
                        Toast.makeText(this, "Erro ao registar.", Toast.LENGTH_SHORT).show()
                    }

            } else {
                Toast.makeText(this, "As senhas não coincidem.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.VoltarRegisto.setOnClickListener {
            val i = Intent(this, Login::class.java)
            startActivity(i)
        }
    }

    private fun RegistoApp.gravarUserBD(email: String) {
        val uid = auth.currentUser?.uid
        val dados =  mapOf(
            "email" to email,
            "id" to uid,
            "nome" to "",
            "cidade" to "",
            "contacto" to ""
        )
        db.collection("PerfilUser")
            .document(uid.toString())
            .set(dados)
            .addOnSuccessListener { Toast.makeText(this,"Dados Gravados com sucesso", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                    e -> Toast.makeText(this,"${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

}