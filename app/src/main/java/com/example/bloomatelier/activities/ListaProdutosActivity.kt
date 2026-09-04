package com.example.bloomatelier.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuItem
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bloomatelier.R
import com.example.bloomatelier.adapters.ProdutoAdapter
import com.example.bloomatelier.database.AppDatabase
import com.example.bloomatelier.database.ProdutoModel
import com.example.bloomatelier.databinding.ActivityListaProdutosBinding

/**
 * Activity responsável pela listagem de todos os produtos.
 *
 * Funcionalidades:
 * - Pesquisa em tempo real
 * - Filtro por categoria
 * - Ordenação
 * - Edição
 * - Eliminação
 * - Resumo estatístico
 */
class ListaProdutosActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListaProdutosBinding
    private lateinit var database: AppDatabase
    private lateinit var adapter: ProdutoAdapter

    // Categoria atualmente selecionada.  Null significa mostrar todas.

    private var categoriaSelecionada: String? = null

    //Tipo de ordenação atual.

    private var ordenacaoSelecionada = "NOME_ASC"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityListaProdutosBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Botão voltar
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // Base de dados
        database = AppDatabase.getDatabase(this)

        // RecyclerView
        binding.recyclerProdutos.layoutManager =
            LinearLayoutManager(this)

        // Adapter
        adapter = ProdutoAdapter(

            emptyList(),

            onEditar = { produto ->

                val intent =
                    Intent(this, NovoProdutoActivity::class.java)

                intent.putExtra(
                    "produtoId",
                    produto.id
                )

                startActivity(intent)
            },

            onEliminar = { produto ->

                confirmarEliminacao(produto)

            }

        )

        binding.recyclerProdutos.adapter = adapter

        // Novo Produto
        binding.fabNovoProduto.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    NovoProdutoActivity::class.java
                )
            )
        }

        configurarFiltros()
        configurarPesquisa()
        configurarOrdenacao()

        carregarProdutos()
        mostrarMensagem()
    }

    /**
     * Atualiza a lista de produtos conforme:
     * - Pesquisa
     * - Categoria
     * - Ordenação
     */
    private fun atualizarLista() {

        val textoPesquisa =
            binding.etPesquisar.text.toString().trim()

        var produtos = when {

            // Todos os produtos
            textoPesquisa.isEmpty() &&
                    categoriaSelecionada == null -> {

                database.produtoDao().listarTodos()
            }

            // Apenas categoria
            textoPesquisa.isEmpty() -> {

                database.produtoDao()
                    .listarPorCategoria(categoriaSelecionada!!)
            }

            // Apenas pesquisa
            categoriaSelecionada == null -> {

                database.produtoDao()
                    .pesquisar(textoPesquisa)
            }

            // Pesquisa + Categoria
            else -> {

                database.produtoDao()
                    .pesquisarPorCategoria(
                        textoPesquisa,
                        categoriaSelecionada!!
                    )
            }
        }

        // Aplicar ordenação
        produtos = when (ordenacaoSelecionada) {

            "NOME_ASC" ->
                produtos.sortedBy { it.nome.lowercase() }

            "NOME_DESC" ->
                produtos.sortedByDescending { it.nome.lowercase() }

            "PRECO_ASC" ->
                produtos.sortedBy { it.preco }

            "PRECO_DESC" ->
                produtos.sortedByDescending { it.preco }

            "STOCK_ASC" ->
                produtos.sortedBy { it.quantidade }

            "STOCK_DESC" ->
                produtos.sortedByDescending { it.quantidade }

            else -> produtos
        }

        // Atualizar RecyclerView
        adapter.atualizarLista(produtos)

        // Mostrar mensagem quando não existem resultados
        if (produtos.isEmpty()) {

            binding.recyclerProdutos.visibility = View.GONE
            binding.tvSemResultados.visibility = View.VISIBLE

        } else {

            binding.recyclerProdutos.visibility = View.VISIBLE
            binding.tvSemResultados.visibility = View.GONE

        }

        atualizarResumo(produtos)
    }

    //Atualiza os cartões de resumo.

    private fun atualizarResumo(
        produtosVisiveis: List<ProdutoModel>
    ) {

        binding.tvResumoProdutos.text =
            database.produtoDao()
                .contarProdutos()
                .toString()

        binding.tvResumoCategorias.text =
            database.produtoDao()
                .contarCategorias()
                .toString()

        binding.tvTotalProdutos.text =
            if (produtosVisiveis.size == 1)
                "1 item"
            else
                "${produtosVisiveis.size} itens"
    }

    //Carrega todos os produtos.

    private fun carregarProdutos() {
        atualizarLista()
    }

    //Configura a pesquisa em tempo real.

    private fun configurarPesquisa() {

        binding.etPesquisar.addTextChangedListener(
            object : TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    atualizarLista()
                }

                override fun afterTextChanged(
                    s: Editable?
                ) {
                }
            }
        )
    }

    //Configura os filtros por categoria.

    private fun configurarFiltros() {

        binding.chipTodas.setOnClickListener {
            categoriaSelecionada = null
            atualizarLista()
        }

        binding.chipFlores.setOnClickListener {
            categoriaSelecionada = "Flores"
            atualizarLista()
        }

        binding.chipPlantas.setOnClickListener {
            categoriaSelecionada = "Plantas"
            atualizarLista()
        }

        binding.chipVasos.setOnClickListener {
            categoriaSelecionada = "Vasos"
            atualizarLista()
        }

        binding.chipAcessorios.setOnClickListener {
            categoriaSelecionada = "Acessórios Florais"
            atualizarLista()
        }

        binding.chipDecoracao.setOnClickListener {
            categoriaSelecionada = "Decoração"
            atualizarLista()
        }
    }

    //Configura o menu de ordenação.

    private fun configurarOrdenacao() {

        binding.btnOrdenar.setOnClickListener {

            val popup = PopupMenu(
                this,
                binding.btnOrdenar
            )

            popup.menuInflater.inflate(
                R.menu.menu_ordenacao,
                popup.menu
            )

            popup.setOnMenuItemClickListener { item ->

                ordenacaoSelecionada = when (item.itemId) {

                    R.id.menu_nome_asc ->
                        "NOME_ASC"

                    R.id.menu_nome_desc ->
                        "NOME_DESC"

                    R.id.menu_preco_asc ->
                        "PRECO_ASC"

                    R.id.menu_preco_desc ->
                        "PRECO_DESC"

                    R.id.menu_stock_asc ->
                        "STOCK_ASC"

                    R.id.menu_stock_desc ->
                        "STOCK_DESC"

                    else ->
                        "NOME_ASC"
                }

                atualizarLista()

                true
            }

            popup.show()
        }
    }


    //Confirma a eliminação de um produto.

    private fun confirmarEliminacao(produto: ProdutoModel) {

        AlertDialog.Builder(this)
            .setTitle("Eliminar Produto")
            .setMessage(
                "Pretende eliminar '${produto.nome}'?"
            )
            .setPositiveButton("Sim") { _, _ ->

                database.produtoDao().eliminar(produto)

                carregarProdutos()

                Toast.makeText(
                    this,
                    "Produto eliminado com sucesso.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    //Mostra mensagens recebidas da Activity anterior.

    private fun mostrarMensagem() {

        val mensagem =
            intent.getStringExtra("mensagem")

        if (!mensagem.isNullOrBlank()) {

            Toast.makeText(
                this,
                mensagem,
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    //Sempre que regressa a este ecrã,  atualiza automaticamente a lista.

    override fun onResume() {
        super.onResume()

        carregarProdutos()
    }
}
