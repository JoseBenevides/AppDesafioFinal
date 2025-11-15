package br.unisanta.appdesafio.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.unisanta.appdesafio.R
import br.unisanta.appdesafio.databinding.ActivityCadastroBinding
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class CadastroUsuarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val db = Firebase.firestore
        auth = Firebase.auth

        binding.btnCadastrar.setOnClickListener {
            val email = binding.edtUsuario.text.toString()
            val senha = binding.edtSenha.text.toString()
            val selectedChipId = binding.chipGroupFuncao.checkedChipId

            val funcao = when (selectedChipId) {
                R.id.chip_usuario -> "Cliente"
                R.id.chip_restaurante -> "Restaurante"
                else -> {
                    Toast.makeText(this, "Selecione uma função", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            auth.createUserWithEmailAndPassword(email, senha)
                .addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        val firebaseUser = authTask.result?.user
                        val uid = firebaseUser?.uid

                        if (uid != null) {
                            val usuario = hashMapOf(
                                "uid" to uid,
                                "email" to email,
                                "funcao" to funcao
                            )

                            db.collection("usuario")
                                .document(uid)
                                .set(usuario)
                                .addOnCompleteListener { firestoreTask ->
                                    if (firestoreTask.isSuccessful) {
                                        Toast.makeText(
                                            this,
                                            "Usuário cadastrado com sucesso",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        binding.edtUsuario.text.clear()
                                        binding.edtSenha.text.clear()
                                        binding.chipGroupFuncao.clearCheck()

                                    } else {
                                        Toast.makeText(
                                            this,
                                            "Erro ao salvar dados do usuário no Firestore",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                        } else {
                            Toast.makeText(this, "Erro: UID não encontrado após cadastro.", Toast.LENGTH_LONG).show()
                        }

                    } else {
                        Toast.makeText(
                            this,
                            "Erro ao cadastrar usuário: ${authTask.exception?.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        binding.fabVolta.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }
    }
}