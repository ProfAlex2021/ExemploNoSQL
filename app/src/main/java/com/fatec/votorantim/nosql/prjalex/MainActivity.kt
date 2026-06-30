package com.fatec.votorantim.nosql.prjalex

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var txtNome: EditText
    private lateinit var txtIdade: EditText

    private lateinit var btnSalvar: Button
    private lateinit var btnExcluir: Button
    private lateinit var btnCancelar: Button
    private lateinit var btnSincronizar: Button

    private lateinit var lstPessoas: ListView

    private val db = FirebaseFirestore.getInstance()

    private val pessoas = mutableListOf<Pessoa>()
    private lateinit var adapter: ArrayAdapter<String>

    private var pessoaSelecionada: Pessoa? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarComponentes()
        configurarEventos()
        carregarPessoasFirestore()
    }

    private fun inicializarComponentes() {

        txtNome = findViewById(R.id.txtNome)
        txtIdade = findViewById(R.id.txtIdade)

        btnSalvar = findViewById(R.id.btnSalvar)
        btnExcluir = findViewById(R.id.btnExcluir)
        btnCancelar = findViewById(R.id.btnCancelar)
        btnSincronizar = findViewById(R.id.btnSincronizar)

        lstPessoas = findViewById(R.id.lstPessoas)

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            mutableListOf()
        )

        lstPessoas.adapter = adapter
    }

    private fun configurarEventos() {

        btnSalvar.setOnClickListener {

            val nome = txtNome.text.toString()
            val idadeTexto = txtIdade.text.toString()

            if (nome.isEmpty() || idadeTexto.isEmpty()) {
                Toast.makeText(
                    this,
                    "Preencha todos os campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val idade = idadeTexto.toInt()

            if (pessoaSelecionada == null) {
                inserirPessoa(nome, idade)
            } else {
                atualizarPessoa(nome, idade)
            }
        }

        btnExcluir.setOnClickListener {

            pessoaSelecionada?.let {

                db.collection("Pessoa")
                    .document(it.id)
                    .delete()
                    .addOnSuccessListener {

                        Toast.makeText(
                            this,
                            "Pessoa excluída",
                            Toast.LENGTH_SHORT
                        ).show()

                        limparCampos()
                        carregarPessoasFirestore()
                    }
            }
        }

        btnCancelar.setOnClickListener {
            limparCampos()
        }

        btnSincronizar.setOnClickListener {
            sincronizarAPI()
        }

        lstPessoas.setOnItemClickListener { _, _, position, _ ->

            pessoaSelecionada = pessoas[position]

            txtNome.setText(pessoaSelecionada!!.nome)
            txtIdade.setText(
                pessoaSelecionada!!.idade.toString()
            )
        }
    }

    private fun inserirPessoa(nome: String, idade: Int) {

        val pessoa = hashMapOf(
            "nome" to nome,
            "idade" to idade
        )

        db.collection("Pessoa")
            .add(pessoa)
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Pessoa salva",
                    Toast.LENGTH_SHORT
                ).show()

                limparCampos()
                carregarPessoasFirestore()
            }
    }

    private fun atualizarPessoa(nome: String, idade: Int) {

        pessoaSelecionada?.let {

            db.collection("Pessoa")
                .document(it.id)
                .update(
                    mapOf(
                        "nome" to nome,
                        "idade" to idade
                    )
                )
                .addOnSuccessListener {

                    Toast.makeText(
                        this,
                        "Pessoa atualizada",
                        Toast.LENGTH_SHORT
                    ).show()

                    limparCampos()
                    carregarPessoasFirestore()
                }
        }
    }

    private fun carregarPessoasFirestore() {

        db.collection("Pessoa")
            .get()
            .addOnSuccessListener { documentos ->

                pessoas.clear()
                adapter.clear()

                for (doc in documentos) {

                    val pessoa = Pessoa(
                        id = doc.id,
                        nome = doc.getString("nome") ?: "",
                        idade = doc.getLong("idade")?.toInt() ?: 0
                    )

                    pessoas.add(pessoa)

                    adapter.add(
                        "${pessoa.nome} - ${pessoa.idade} anos"
                    )
                }

                adapter.notifyDataSetChanged()
            }
    }

    private fun sincronizarAPI() {

        RetrofitClient.api.listarPessoa()
            .enqueue(object : Callback<Map<String, Pessoa>> {

                override fun onResponse(
                    call: Call<Map<String, Pessoa>>,
                    response: Response<Map<String, Pessoa>>
                ) {

                    if (response.isSuccessful) {

                        response.body()?.forEach { (_, pessoa) ->

                            db.collection("Pessoa")
                                .add(
                                    hashMapOf(
                                        "nome" to pessoa.nome,
                                        "idade" to pessoa.idade
                                    )
                                )
                        }

                        Toast.makeText(
                            this@MainActivity,
                            "Sincronização concluída",
                            Toast.LENGTH_SHORT
                        ).show()

                        carregarPessoasFirestore()
                    }
                }

                override fun onFailure(
                    call: Call<Map<String, Pessoa>>,
                    t: Throwable
                ) {

                    Toast.makeText(
                        this@MainActivity,
                        "Erro: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun limparCampos() {

        txtNome.text.clear()
        txtIdade.text.clear()

        pessoaSelecionada = null

        txtNome.requestFocus()
    }
}