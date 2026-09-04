package com.example.bloomatelier.activities

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.bloomatelier.R
import com.example.bloomatelier.database.AppDatabase
import com.example.bloomatelier.database.ProdutoModel
import com.example.bloomatelier.utils.SessionManager
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var database: AppDatabase
    private lateinit var sessionManager: SessionManager

    // Estatísticas
    private lateinit var tvTotalProdutos: TextView
    private lateinit var tvCategorias: TextView
    private lateinit var tvStockBaixo: TextView
    private lateinit var tvSemStock: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        database = AppDatabase.getDatabase(this)
        sessionManager = SessionManager(this)

        // Estatísticas
        tvTotalProdutos = findViewById(R.id.tvTotalProdutos)
        tvCategorias = findViewById(R.id.tvCategorias)
        tvStockBaixo = findViewById(R.id.tvStockBaixo)
        tvSemStock = findViewById(R.id.tvSemStock)

        // Cartões
        val cardNovoProduto =
            findViewById<MaterialCardView>(R.id.cardNovoProduto)

        val cardStock =
            findViewById<MaterialCardView>(R.id.cardStock)

        val cardCategorias =
            findViewById<MaterialCardView>(R.id.cardCategorias)

        val cardLogout =
            findViewById<MaterialCardView>(R.id.cardLogout)

        // Inserir produtos iniciais
        inserirProdutosIniciais()

        // Carregar estatísticas
        carregarEstatisticas()

        // Novo Produto
        cardNovoProduto.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    NovoProdutoActivity::class.java
                )
            )
        }

        // Lista de Produtos
        cardStock.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    ListaProdutosActivity::class.java
                )
            )
        }

        // Inventário
        cardCategorias.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    GestaoInventarioActivity::class.java
                )
            )
        }

        // Logout
        cardLogout.setOnClickListener {

            AlertDialog.Builder(this)
                .setTitle("Terminar sessão")
                .setMessage("Tem a certeza que pretende sair?")
                .setPositiveButton("Sim") { _, _ ->

                    sessionManager.logout()

                    val intent =
                        Intent(
                            this,
                            LoginActivity::class.java
                        )

                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)

                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    // Inserir produtos iniciais
    private fun inserirProdutosIniciais() {

        // Só inserir se ainda não existirem produtos
        if (database.produtoDao().contarProdutos() > 0) {
            return
        }

        val produtos = listOf(

            // Flores

            ProdutoModel(
                nome = "Rosa Vermelha",
                categoria = "Flores",
                quantidade = 25,
                preco = 3.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.rosas)
            ),

            ProdutoModel(
                nome = "Tulipa",
                categoria = "Flores",
                quantidade = 20,
                preco = 2.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.tulipas)
            ),

            ProdutoModel(
                nome = "Orquídea",
                categoria = "Flores",
                quantidade = 8,
                preco = 18.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.orquideas)
            ),

            ProdutoModel(
                nome = "Girassol",
                categoria = "Flores",
                quantidade = 15,
                preco = 4.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.girassol)
            ),

            ProdutoModel(
                nome = "Peónia",
                categoria = "Flores",
                quantidade = 10,
                preco = 5.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.peonias)
            ),

            // Plantas

            ProdutoModel(
                nome = "Monstera",
                categoria = "Plantas",
                quantidade = 6,
                preco = 28.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.monstera)
            ),

            ProdutoModel(
                nome = "Ficus",
                categoria = "Plantas",
                quantidade = 5,
                preco = 24.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.ficus)
            ),

            ProdutoModel(
                nome = "Cacto",
                categoria = "Plantas",
                quantidade = 15,
                preco = 8.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.cacto)
            ),

            ProdutoModel(
                nome = "Lírio da Paz",
                categoria = "Plantas",
                quantidade = 8,
                preco = 16.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.liriopaz)
            ),

            // Vasos

            ProdutoModel(
                nome = "Cerâmica",
                categoria = "Vasos",
                quantidade = 12,
                preco = 15.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.vasoceramica)
            ),

            ProdutoModel(
                nome = "Cimento",
                categoria = "Vasos",
                quantidade = 8,
                preco = 18.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.vasocimento)
            ),

            ProdutoModel(
                nome = "Vidro",
                categoria = "Vasos",
                quantidade = 10,
                preco = 12.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.jarra)
            ),

            ProdutoModel(
                nome = "Terracota",
                categoria = "Vasos",
                quantidade = 14,
                preco = 9.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.vasoterracota)
            ),

            // Decoração

            ProdutoModel(
                nome = "Velas",
                categoria = "Decoração",
                quantidade = 20,
                preco = 7.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.velasdecorativas)
            ),

            ProdutoModel(
                nome = "Cestos",
                categoria = "Decoração",
                quantidade = 7,
                preco = 22.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.vasosbabu)
            ),

            ProdutoModel(
                nome = "Fitas",
                categoria = "Decoração",
                quantidade = 30,
                preco = 3.00,
                descricao = "",
                imagem = imagemDrawable(R.drawable.fitas)
            ),

            ProdutoModel(
                nome = "Musgo Decorativo",
                categoria = "Decoração",
                quantidade = 12,
                preco = 6.50,
                descricao = "",
                imagem = imagemDrawable(R.drawable.musgodecorativo)
            )
        )

        // Guardar os produtos na base de dados
        produtos.forEach { produto ->
            database.produtoDao().inserir(produto)
        }
    }

    // Converter imagem do drawable para URI
    private fun imagemDrawable(resourceId: Int): String {

        return "android.resource://$packageName/$resourceId"
    }

    // Atualizar estatísticas
    override fun onResume() {
        super.onResume()

        carregarEstatisticas()
    }

    private fun carregarEstatisticas() {

        tvTotalProdutos.text =
            database.produtoDao()
                .contarProdutos()
                .toString()

        tvCategorias.text =
            database.produtoDao()
                .contarCategorias()
                .toString()

        tvStockBaixo.text =
            database.produtoDao()
                .contarStockBaixo()
                .toString()

        tvSemStock.text =
            database.produtoDao()
                .contarSemStock()
                .toString()
    }
}