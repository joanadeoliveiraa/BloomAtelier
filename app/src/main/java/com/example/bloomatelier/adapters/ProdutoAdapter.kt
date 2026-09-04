package com.example.bloomatelier.adapters

import android.net.Uri
import android.view.LayoutInflater
import java.text.NumberFormat
import java.util.Locale
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bloomatelier.R
import com.example.bloomatelier.database.ProdutoModel
import com.example.bloomatelier.databinding.ItemProdutoBinding

/**
 * Adapter responsável por apresentar os produtos no RecyclerView.
 */
class ProdutoAdapter(
    private var listaProdutos: List<ProdutoModel>,
    private val onEditar: (ProdutoModel) -> Unit,
    private val onEliminar: (ProdutoModel) -> Unit
) : RecyclerView.Adapter<ProdutoAdapter.ProdutoViewHolder>() {

    inner class ProdutoViewHolder(val binding: ItemProdutoBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProdutoViewHolder {

        val binding = ItemProdutoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ProdutoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProdutoViewHolder, position: Int) {

        val produto = listaProdutos[position]

        with(holder.binding) {

            tvNome.text = produto.nome
            tvCategoria.text = produto.categoria
            tvQuantidade.text = "${produto.quantidade} un."
            tvPreco.text = NumberFormat.getCurrencyInstance(Locale("pt", "PT")).format(produto.preco)

            // Estado do stock
            when {
                produto.quantidade == 0 -> {
                    tvEstado.text = "● Sem stock"
                    tvEstado.setTextColor(root.context.getColor(R.color.error))
                }
                produto.quantidade <= 5 -> {
                    tvEstado.text = "● Stock baixo"
                    tvEstado.setTextColor(root.context.getColor(R.color.stock_low))
                }
                else -> {
                    tvEstado.text = "● Disponível"
                    tvEstado.setTextColor(root.context.getColor(R.color.primary_green))
                }
            }

            // Fotografia do produto
            if (produto.imagem.isNotEmpty()) {

                try {
                    imgProduto.setImageURI(Uri.parse(produto.imagem))
                } catch (e: Exception) {
                    imgProduto.setImageResource(R.drawable.ic_imagem_placeholder)
                }

            } else {

                imgProduto.setImageResource(R.drawable.ic_imagem_placeholder)

            }

            // Botão Editar
            btnEditar.setOnClickListener {
                onEditar(produto)
            }

            // Botão Eliminar
            btnEliminar.setOnClickListener {
                onEliminar(produto)
            }
        }
    }

    override fun getItemCount(): Int = listaProdutos.size

    /**
     * Atualiza a lista de produtos.
     */
    fun atualizarLista(novaLista: List<ProdutoModel>) {
        listaProdutos = novaLista
        notifyDataSetChanged()
    }
}