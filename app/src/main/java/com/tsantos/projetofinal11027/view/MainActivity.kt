package com.tsantos.projetofinal11027.view

import android.R
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tsantos.projetofinal11027.Adapter.ServicosAdapter
import com.tsantos.projetofinal11027.databinding.ActivityMainBinding
import com.tsantos.projetofinal11027.model.Servicos

class MainActivity : AppCompatActivity() {
    private val binding by lazy{ ActivityMainBinding.inflate(layoutInflater) }

    private val auth by lazy{ FirebaseAuth.getInstance() }

    private val db by lazy { FirebaseFirestore.getInstance() }

    private lateinit var adapter: ServicosAdapter

    private val serv = ArrayList<Servicos>()


    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)

        if (auth.currentUser == null) {
            startActivity(Intent(this, Login::class.java)) // ou a tua activity de login
            finish()
            return
        }

        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
                val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                 v.updatePadding(bars.left, bars.top, bars.right, bars.bottom)
                 insets
        }

        adapter = ServicosAdapter(serv)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        CarregarServicos()
        carregarFotoPerfil()

        val email = auth.currentUser?.email
        val userid = auth.currentUser?.uid ?: return

        db.collection("PerfilUser")
            .document(userid)
            .get()
            .addOnSuccessListener { doc ->
                val nome = doc.getString("nome") ?: "Olá"
                binding.lbnUser.text = nome

                // Carregar a foto se existir
                val fotoPath = doc.getString("fotoPath")
                if (!fotoPath.isNullOrEmpty()) {
                    binding.perfilImage.setImageURI(Uri.parse(fotoPath))
                } else {
                    binding.perfilImage.setImageResource(R.drawable.ic_btn_speak_now)
                }
            }
            .addOnFailureListener {
                binding.lbnUser.text = "Olá"
                binding.perfilImage.setImageResource(R.drawable.ic_btn_speak_now)
            }




        binding.btnSair.setOnClickListener {
            auth.signOut()
            finish()
        }

        binding.perfilImage.setOnClickListener {
            val i = Intent(this, PerfilRegisto::class.java)
            i.putExtra("email", email)
            startActivity(i)
        }

    }

    private fun CarregarServicos() {
        db.collection("Servicos")
            .get()
            .addOnSuccessListener { snapshot ->
                serv.clear()
                for (doc in snapshot) {
                    val servico = doc.toObject(Servicos::class.java)
                    servico.id = doc.id
                    serv.add(servico)
                }
                adapter.notifyDataSetChanged()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao carregar serviços", Toast.LENGTH_SHORT).show()
            }
    }

    private fun carregarFotoPerfil() {
        val userid = auth.currentUser?.uid ?: return

        db.collection("PerfilUser")
            .document(userid)
            .get()
            .addOnSuccessListener { doc ->
                val fotoPath = doc.getString("fotoPath")
                if (!fotoPath.isNullOrEmpty()) {
                    // Carrega a foto local se existir
                    binding.perfilImage.setImageURI(Uri.parse(fotoPath))
                } else {
                    // Opcional: colocar imagem padrão
                    binding.perfilImage.setImageResource(R.drawable.ic_btn_speak_now)
                }
            }
            .addOnFailureListener {
                // Opcional: lidar com falha, colocar imagem padrão
                binding.perfilImage.setImageResource(R.drawable.ic_btn_speak_now)
            }
    }
}