package com.example.bloomatelier.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bloomatelier.database.AppDatabase
import com.example.bloomatelier.databinding.ActivityGestaoInventarioBinding
import java.text.NumberFormat
import java.util.Locale

class GestaoInventarioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGestaoInventarioBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityGestaoInventarioBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ============================================================
        // CABEÇALHO
        // ============================================================

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        // ============================================================
        // CARREGAR DADOS
        // ============================================================

        carregarDados()
    }

    override fun onResume() {
        super.onResume()

        // Atualiza os dados sempre que a página volta a ficar visível.
        // Isto garante que o inventário apresenta os valores mais recentes
        // depois de adicionar, editar ou eliminar um produto.

        carregarDados()
    }

    // ============================================================
    // CARREGAR DADOS DO INVENTÁRIO
    // ============================================================

    private fun carregarDados() {

        val dao = AppDatabase
            .getDatabase(this)
            .produtoDao()

        // ============================================================
        // ESTATÍSTICAS GERAIS
        // ============================================================

        val totalProdutos =
            dao.contarProdutos()

        val totalCategorias =
            dao.contarCategorias()

        val stockBaixo =
            dao.contarStockBaixo()

        val valorInventario =
            dao.calcularValorInventario() ?: 0.0

        // ============================================================
        // VALOR DO INVENTÁRIO POR CATEGORIA
        // ============================================================

        val valorFlores =
            dao.valorCategoria("Flores") ?: 0.0

        val valorPlantas =
            dao.valorCategoria("Plantas") ?: 0.0

        val valorVasos =
            dao.valorCategoria("Vasos") ?: 0.0

        val valorAcessorios =
            dao.valorCategoria("Acessórios Florais") ?: 0.0

        val valorDecoracao =
            dao.valorCategoria("Decoração") ?: 0.0

        // ============================================================
        // LISTAS DE ALERTAS
        // ============================================================

        val listaStockBaixo =
            dao.produtosStockBaixo()

        val listaSemStock =
            dao.produtosSemStock()

        // ============================================================
        // DESTAQUES DO INVENTÁRIO
        // ============================================================

        val produtoMaisCaro =
            dao.produtoMaisCaro()

        val produtoMaiorStock =
            dao.produtoMaiorStock()

        // ============================================================
        // ATUALIZAR ESTATÍSTICAS
        // ============================================================

        binding.tvProdutos.text =
            totalProdutos.toString()

        binding.tvCategorias.text =
            totalCategorias.toString()

        binding.tvStockBaixo.text =
            stockBaixo.toString()

        binding.tvValorInventario.text =
            formatarEuro(valorInventario)

        // ============================================================
        // ATUALIZAR VALOR POR CATEGORIA
        // ============================================================

        binding.tvValorFlores.text =
            "Flores: ${formatarEuro(valorFlores)}"

        binding.tvValorPlantas.text =
            "Plantas: ${formatarEuro(valorPlantas)}"

        binding.tvValorVasos.text =
            "Vasos: ${formatarEuro(valorVasos)}"

        binding.tvValorAcessorios.text =
            "Acessórios: ${formatarEuro(valorAcessorios)}"

        binding.tvValorDecoracao.text =
            "Decoração: ${formatarEuro(valorDecoracao)}"

        // ============================================================
        // PRODUTOS COM STOCK BAIXO
        // ============================================================

        binding.tvStockBaixoLista.text =
            if (listaStockBaixo.isEmpty()) {

                "Sem produtos."

            } else {

                listaStockBaixo.joinToString("\n") {
                    "• ${it.nome} (${it.quantidade} un.)"
                }
            }

        // ============================================================
        // PRODUTOS SEM STOCK
        // ============================================================

        binding.tvSemStock.text =
            if (listaSemStock.isEmpty()) {

                "Sem produtos."

            } else {

                listaSemStock.joinToString("\n") {
                    "• ${it.nome}"
                }
            }

        // ============================================================
        // PRODUTO MAIS CARO
        // ============================================================

        binding.tvProdutoMaisCaro.text =
            produtoMaisCaro?.let {

                "${it.nome} · ${formatarEuro(it.preco)}"

            } ?: "Sem informação"

        // ============================================================
        // PRODUTO COM MAIOR STOCK
        // ============================================================

        binding.tvMaiorStock.text =
            produtoMaiorStock?.let {

                "${it.nome} · ${it.quantidade} un."

            } ?: "Sem informação"
    }

    // ============================================================
    // FORMATAR VALORES EM EUROS
    // ============================================================

    private fun formatarEuro(valor: Double): String {

        val formato =
            NumberFormat.getCurrencyInstance(
                Locale("pt", "PT")
            )

        return formato.format(valor)
    }
}