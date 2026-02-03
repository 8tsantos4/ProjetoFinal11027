package com.tsantos.projetofinal11027.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.MarkerOptions
import com.tsantos.projetofinal11027.R
import com.tsantos.projetofinal11027.databinding.ActivityDescricaoViewBinding


class DescricaoView : AppCompatActivity(), OnMapReadyCallback {

    private val binding by lazy { ActivityDescricaoViewBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {


        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as SupportMapFragment

        mapFragment.getMapAsync(this)




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val nome = intent.getStringExtra("servico")
        val categoria = intent.getStringExtra("categoria")
        val descricao = intent.getStringExtra("descricao")
        val preco = intent.getStringExtra("preco")

        binding.lbnServico.text = nome
        binding.lbnCategoria.text = categoria
        binding.lbnDescricao.text = descricao
        binding.lbnPreco.text = preco

        binding.btnSair.setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
            finish()
        }



    }


    override fun onMapReady(googleMap: GoogleMap) {
        val local = com.google.android.gms.maps.model.LatLng(41.15181122709443, -8.590668103925234) // exemplo: CinelPorto

        googleMap.addMarker(MarkerOptions().position(local).title("Local do Serviço"))
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(local, 11f))
    }
}