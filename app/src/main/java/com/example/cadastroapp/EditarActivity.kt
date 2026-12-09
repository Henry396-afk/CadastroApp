package com.example.cadastroapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class EditarActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var idUsuario: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar)

        val nome = findViewById<EditText>(R.id.edtNomeEditar)
        val email = findViewById<EditText>(R.id.edtEmailEditar)
        val telefone = findViewById<EditText>(R.id.edtTelefoneEditar)
        val atualizar = findViewById<Button>(R.id.btnAtualizar)

        idUsuario = intent.getStringExtra("id") ?: ""

        if (idUsuario.isEmpty()) {
            Toast.makeText(this, "Usuário não informado", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Buscar dados existentes
        db.collection("usuarios")
            .document(idUsuario)
            .get()
            .addOnSuccessListener { documento ->

                if (documento.exists()) {
                    nome.setText(documento.getString("nome"))
                    email.setText(documento.getString("email"))
                    telefone.setText(documento.getString("telefone"))
                } else {
                    Toast.makeText(
                        this,
                        "Cadastro não encontrado",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao buscar cadastro",
                    Toast.LENGTH_SHORT
                ).show()
            }

        // Atualizar dados
        atualizar.setOnClickListener {

            val dados = hashMapOf(
                "nome" to nome.text.toString().trim(),
                "email" to email.text.toString().trim(),
                "telefone" to telefone.text.toString().trim()
            )

            if (dados.values.any { it.isBlank() }) {
                Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            db.collection("usuarios")
                .document(idUsuario)
                .update(dados)
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Cadastro atualizado!",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Erro ao atualizar: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }
}