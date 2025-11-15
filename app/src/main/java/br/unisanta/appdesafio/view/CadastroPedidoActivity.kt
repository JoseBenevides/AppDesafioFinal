package br.unisanta.appdesafio.view

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.unisanta.appdesafio.R
import br.unisanta.appdesafio.databinding.ActivityCadastroPedidoBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class CadastroPedidoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroPedidoBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCadastroPedidoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = Firebase.firestore

        binding.btnEnviar.setOnClickListener{
            val descricao = binding.edtItem.text.toString()

            if (descricao.isEmpty()) {
                Toast.makeText(this, "A descrição do pedido não pode estar vazia.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val pedido = hashMapOf(
                "descricao" to descricao,
                "status" to "Pendente"
                // Você pode adicionar campos como "data" e "status" aqui
            )

            // ALTERAÇÃO: Mudança de "pedido" para "pedidos" para uniformizar a coleção
            db.collection(
                "pedido")
                .add(pedido)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful){
                        Toast.makeText(
                            this,
                            "Pedido cadastrado com sucesso",
                            Toast.LENGTH_SHORT
                        ).show()

                        binding.edtItem.text.clear()

                    } else {
                        Toast.makeText(
                            this,
                            "Erro ao cadastrar Pedido: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }
    }
}