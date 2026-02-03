package com.tsantos.projetofinal11027.view

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.tsantos.projetofinal11027.R
import com.tsantos.projetofinal11027.databinding.ActivityPerfilRegistoBinding
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class PerfilRegisto : AppCompatActivity() {

    val binding by lazy { ActivityPerfilRegistoBinding.inflate(layoutInflater) }

    private val auth by lazy { FirebaseAuth.getInstance() }

    private val db by lazy { FirebaseFirestore.getInstance() }

    private lateinit var imagem: ImageView

    private lateinit var caminho: Uri

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val email = auth.currentUser?.email

        binding.edtEmailRegisto.setText(email)

        binding.edtEmailRegisto.isEnabled = false

        carregarDados()

        configurarDatePicker()


        binding.btnGravar.setOnClickListener {
            atualizarPerfil()
        }
        binding.btnEliminar.setOnClickListener {
            eliminarPerfil()
        }

        binding.btnVoltar.setOnClickListener {
            val i = Intent(this, MainActivity::class.java)
            startActivity(i)
            finish()
        }

        imagem = binding.perfilImage
        val btnTirarFoto = binding.btnCarregarFoto



        binding.btnCarregarFoto.setOnClickListener {
            if (checkSelfPermission(android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchCamera()
            }else{
                requestPermission.launch(android.Manifest.permission.CAMERA)
            }
        }
    }

    private fun carregarDados() {
        val userid = auth.currentUser?.uid
        db.collection("PerfilUser")
            .document(userid.toString())
            .get()
            .addOnSuccessListener {
                if (it.get("nome") != null) {
                    binding.edtNomeRegisto.setText(it.get("nome").toString())
                    binding.edtCidadeRegisto.setText(it.get("cidade").toString())
                    binding.edtTelefoneRegisto.setText(it.get("contacto").toString())
                    binding.etDate.setText(it.get("dataNascimento").toString())

                    val fotoPath = it.getString("fotoPath")
                    if (!fotoPath.isNullOrEmpty()) {
                        imagem.setImageURI(Uri.parse(fotoPath))
                    }

                } else {
                    binding.edtNomeRegisto.setText("")
                    binding.edtCidadeRegisto.setText("")
                    binding.edtTelefoneRegisto.setText("")
                    binding.etDate.setText("")
                }

            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun configurarDatePicker() {
        val dateEditText = binding.etDate

        dateEditText.setOnClickListener {

            val constraintsBuilder =
                CalendarConstraints.Builder()
                    .setValidator(DateValidatorPointBackward.now())
                    .build()

            // Cria o date picker
            val datePicker =
                MaterialDatePicker.Builder.datePicker()
                    .setTitleText("Selecione uma data")
                    .setCalendarConstraints(constraintsBuilder)
                    .build()

            // Quando o usuário confirma
            datePicker.addOnPositiveButtonClickListener { selection ->
                val date = Date(selection)
                val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                dateEditText.setText(format.format(date))
            }

            // Mostra o modal
            datePicker.show(supportFragmentManager, "DATE_PICKER")
        }
    }


    private fun atualizarPerfil() {
        val userid = auth.currentUser?.uid



        val dados = mapOf(
            "id" to userid,
            "nome" to binding.edtNomeRegisto.text.toString(),
            "cidade" to binding.edtCidadeRegisto.text.toString(),
            "contacto" to binding.edtTelefoneRegisto.text.toString(),
            "dataNascimento" to binding.etDate.text.toString()
        )

        db.collection("PerfilUser")
            .document(userid.toString())
            .set(dados, SetOptions.merge())
            .addOnSuccessListener {
                Toast.makeText(this, "dados carregados com sucesso", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
            }


    }

    private fun eliminarPerfil() {
        val userid = auth.currentUser?.uid
        db.collection("PerfilUser")
            .document(userid.toString())
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Perfil eliminado com sucesso", Toast.LENGTH_SHORT).show()
                auth.currentUser?.delete()
                val i = Intent(this, Login::class.java)
                startActivity(i)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private val TirarFoto =registerForActivityResult(ActivityResultContracts.TakePicture()){
            sucess ->
        if(sucess) {
            imagem.setImageURI(caminho)
            guardarCaminhoNoFirestore(caminho.toString())
        }
    }

    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCamera()
        }
    }

    private fun launchCamera() {
        val fotoFicheiro = createImageFile()
        caminho= FileProvider.getUriForFile(
            this,
            "${this.packageName}.fileprovider",
            fotoFicheiro
        )
        TirarFoto.launch(caminho)

    }

    private fun createImageFile(): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: throw IllegalStateException("Não foi possível acessar o diretório de imagens")

        // garante que a pasta existe
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }

        return File.createTempFile("JPEG_${timestamp}_", ".jpg", storageDir)
    }

    private fun guardarCaminhoNoFirestore(caminhoFoto: String) {
        val userid = auth.currentUser?.uid ?: return

        db.collection("PerfilUser")
            .document(userid)
            .update("fotoPath", caminhoFoto)
            .addOnSuccessListener {
                Toast.makeText(this, "Caminho da foto guardado", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Erro ao guardar caminho da foto", Toast.LENGTH_SHORT).show()
            }
    }


}


