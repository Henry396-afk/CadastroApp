package com.example.cadastroapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore

class ListarActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var recycler: RecyclerView
    private val usuarios = mutableListOf<Usuario>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_listar)

        recycler = findViewById(R.id.recyclerUsuarios)
        recycler.layoutManager = LinearLayoutManager(this)

        carregarUsuarios()
    }

    override fun onResume() {
        super.onResume()
        if (::recycler.isInitialized) {
            carregarUsuarios()
        }
    }

    private fun carregarUsuarios() {

        db.collection("usuarios")
            .get()
            .addOnSuccessListener { resultado ->

                usuarios.clear()

                for (documento in resultado) {
                    val usuario = Usuario(
                        id = documento.id,
                        nome = documento.getString("nome") ?: "",
                        email = documento.getString("email") ?: "",
                        telefone = documento.getString("telefone") ?: ""
                    )

                    usuarios.add(usuario)
                }

                recycler.adapter = UsuarioAdapter(usuarios)
            }
            .addOnFailureListener {
                Toast.makeText(
                    this,
                    "Erro ao carregar usuários: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    inner class UsuarioAdapter(
        private val lista: List<Usuario>
    ) : RecyclerView.Adapter<UsuarioAdapter.UsuarioViewHolder>() {

        inner class UsuarioViewHolder(view: View) :
            RecyclerView.ViewHolder(view) {

            val nome: TextView = view.findViewById(R.id.txtNome)
            val email: TextView = view.findViewById(R.id.txtEmail)
            val telefone: TextView = view.findViewById(R.id.txtTelefone)
            val editar: Button = view.findViewById(R.id.btnEditar)
            val excluir: Button = view.findViewById(R.id.btnExcluir)
        }

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): UsuarioViewHolder {

            val layout = LinearLayout(this@ListarActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(24, 20, 24, 20)
            }

            val inflater = layoutInflater
            val view = inflater.inflate(
                R.layout.item_usuario,
                parent,
                false
            )

            return UsuarioViewHolder(view)
        }

        override fun onBindViewHolder(
            holder: UsuarioViewHolder,
            position: Int
        ) {

            val usuario = lista[position]

            holder.nome.text = usuario.nome
            holder.email.text = usuario.email
            holder.telefone.text = usuario.telefone

            holder.editar.setOnClickListener {

                val intent = Intent(
                    this@ListarActivity,
                    EditarActivity::class.java
                )

                intent.putExtra("id", usuario.id)
                startActivity(intent)
            }

            holder.excluir.setOnClickListener {

                db.collection("usuarios")
                    .document(usuario.id)
                    .delete()
                    .addOnSuccessListener {
                        Toast.makeText(
                            this@ListarActivity,
                            "Usuário excluído!",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarUsuarios()
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            this@ListarActivity,
                            "Erro ao excluir",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        }

        override fun getItemCount(): Int = lista.size
    }
}