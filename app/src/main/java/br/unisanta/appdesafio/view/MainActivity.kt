package br.unisanta.appdesafio.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.unisanta.appdesafio.R
import br.unisanta.appdesafio.databinding.ActivityMainBinding
import br.unisanta.appdesafio.model.Usuario // Certifique-se de que a classe Usuario está importada
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth
    private val db = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        auth = Firebase.auth

        binding.btnLogar.setOnClickListener {
            val email = binding.edtLoginusuario.text.toString()
            val senha = binding.edtLoginsenha.text.toString()

            if (email.isEmpty() || senha.isEmpty()) {
                Toast.makeText(this, "Preencha o e-mail e a senha.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, senha)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Login feito com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        val currentUserId = auth.currentUser?.uid

                        if (currentUserId != null) {
                            // Busca APENAS o documento do usuário logado pelo UID
                            db.collection("usuario")
                                .document(currentUserId)
                                .get()
                                .addOnSuccessListener { documentSnapshot ->
                                    val usuario = documentSnapshot.toObject(Usuario::class.java)

                                    if (usuario?.funcao == "Restaurante") {
                                        val intent = Intent(this, ListaPedidosActivity::class.java)
                                        startActivity(intent)
                                    } else if (usuario?.funcao == "Cliente") {
                                        val intent = Intent(this, CadastroPedidoActivity::class.java)
                                        startActivity(intent)
                                    } else {
                                        Toast.makeText(this, "Perfil de usuário não encontrado ou função inválida.", Toast.LENGTH_LONG).show()
                                        auth.signOut() // Opcional: Desloga o usuário se o perfil estiver incompleto
                                    }
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Erro ao buscar perfil de usuário.", Toast.LENGTH_LONG).show()
                                }
                        } else {
                            Toast.makeText(this, "Erro: UID do usuário logado não encontrado.", Toast.LENGTH_LONG).show()
                        }
                    } else {
                        Toast.makeText(
                            this,
                            "Erro no login: ${task.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        binding.btnLogincadastrar.setOnClickListener {
            val intent = Intent(this, CadastroUsuarioActivity::class.java)
            startActivity(intent)
        }
    }
}