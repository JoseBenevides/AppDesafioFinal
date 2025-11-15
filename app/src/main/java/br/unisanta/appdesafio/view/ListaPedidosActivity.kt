package br.unisanta.appdesafio.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import br.unisanta.appdesafio.R
import br.unisanta.appdesafio.adapter.PedidosAdapter // Certifique-se de que PedidosAdapter está importado
import br.unisanta.appdesafio.databinding.ActivityListaPedidosBinding
import br.unisanta.appdesafio.model.Pedido // Certifique-se de que a classe Pedido está importada
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class ListaPedidosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaPedidosBinding
    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityListaPedidosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        binding.rvItems.layoutManager = LinearLayoutManager(this)

        buscarTarefasDoFirestore()

        binding.fabVolta.setOnClickListener {
            finish()
        }
    }

    private fun buscarTarefasDoFirestore() {
        val listaPedido = mutableListOf<Pedido>()

        db.collection("pedido")
            .get()
            .addOnSuccessListener { queryResult ->
                for (documento in queryResult.documents) {
                    val pedido = documento.toObject(Pedido::class.java)

                    if (pedido != null) {
                        listaPedido.add(pedido)
                        // Este Toast deve aparecer para CADA pedido se estiver lendo corretamente
                        Toast.makeText(this, "Lido: ${pedido.descricao} | Status: ${pedido.status}", Toast.LENGTH_SHORT).show()
                    } else {
                        // Se este Toast aparecer, o problema é 100% na sua classe Pedido.kt
                        Toast.makeText(this, "ERRO: Documento não pôde ser convertido (Pedido.kt)", Toast.LENGTH_LONG).show()
                    }

                }

                val adapter = PedidosAdapter(listaPedido)
                binding.rvItems.adapter = adapter

            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Erro ao buscar tarefas: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}