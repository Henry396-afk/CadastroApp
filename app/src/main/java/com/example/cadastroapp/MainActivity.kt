package com.example.cadastroapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private var db = FirebaseFirestore.getInstance()
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser == null) {
            auth.signInAnonymously()
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Login realizado com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Erro no login: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        val nome = findViewById<EditText>(R.id.edtNome)
        val email = findViewById<EditText>(R.id.edtEmail)
        val telefone = findViewById<EditText>(R.id.edtTelefone)
        val salvar = findViewById<Button>(R.id.btnSalvar)
        val listar = findViewById<Button>(R.id.btnListar)

        salvar.setOnClickListener {

            val nomeTexto = nome.text.toString().trim()
            val emailTexto = email.text.toString().trim()
            val telefoneTexto = telefone.text.toString().trim()

            if (nomeTexto.isEmpty() ||
                emailTexto.isEmpty() ||
                telefoneTexto.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val usuario = hashMapOf(
                "nome" to nomeTexto,
                "email" to emailTexto,
                "telefone" to telefoneTexto
            )

            db.collection("usuarios")
                .add(usuario)
                .addOnSuccessListener {
                    Toast.makeText(
                        this,
                        "Cadastro realizado com sucesso!",
                        Toast.LENGTH_SHORT
                    ).show()

                    nome.text.clear()
                    email.text.clear()
                    telefone.text.clear()
                }
                .addOnFailureListener {
                    Toast.makeText(
                        this,
                        "Erro ao cadastrar: ${it.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }

        listar.setOnClickListener {
            startActivity(
                Intent(this, ListarActivity::class.java)
            )
        }
    }
}