package com.example.bloomatelier.activities

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.bloomatelier.database.AppDatabase
import com.example.bloomatelier.database.ProdutoModel
import com.example.bloomatelier.databinding.ActivityNovoProdutoBinding

class NovoProdutoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNovoProdutoBinding
    private lateinit var database: AppDatabase

    private var produtoId = -1
    private var imagemSelecionada: String = ""

    // SELEÇÃO DE IMAGEM

    private val selecionarImagem =
        registerForActivityResult(
            ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->

            uri?.let {

                imagemSelecionada = it.toString()

                binding.imgProduto.setImageURI(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityNovoProdutoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // CABEÇALHO

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        database = AppDatabase.getDatabase(this)

        // CATEGORIAS

        val categorias = listOf(
            "Flores",
            "Plantas",
            "Vasos",
            "Decoração"
        )

        // DROPDOWN PERSONALIZADO

        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            categorias
        ) {

            override fun getView(
                position: Int,
                convertView: android.view.View?,
                parent: ViewGroup
            ): android.view.View {

                val textView = TextView(this@NovoProdutoActivity)

                textView.layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )

                textView.text = getItem(position)

                textView.setTextColor(
                    Color.parseColor("#26352C")
                )

                textView.textSize = 14f

                textView.gravity = Gravity.CENTER_VERTICAL

                textView.setPadding(
                    18,
                    16,
                    18,
                    16
                )

                textView.background = GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = 14f
                }

                return textView
            }
        }

        binding.spCategoria.setAdapter(adapter)

        // FUNDO DO MENU

        binding.spCategoria.setDropDownBackgroundDrawable(
            GradientDrawable().apply {
                setColor(Color.WHITE)
                cornerRadius = 18f
                setStroke(
                    1,
                    Color.parseColor("#E5DED4")
                )
            }
        )

        binding.spCategoria.dropDownVerticalOffset = 6

        binding.spCategoria.elevation = 4f

        // ABRIR LISTA DE CATEGORIAS

        binding.spCategoria.setOnClickListener {
            binding.spCategoria.showDropDown()
        }

        binding.spCategoria.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.spCategoria.showDropDown()
            }
        }

        // FOTOGRAFIA

        binding.imgProduto.setOnClickListener {

            selecionarImagem.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageOnly
                )
            )
        }

        // EDITAR PRODUTO

        produtoId = intent.getIntExtra(
            "produtoId",
            -1
        )

        if (produtoId != -1) {

            val produto =
                database.produtoDao().procurarPorId(produtoId)

            produto?.let {

                binding.etNome.setText(it.nome)

                binding.spCategoria.setText(
                    it.categoria,
                    false
                )

                binding.etQuantidade.setText(
                    it.quantidade.toString()
                )

                binding.etPreco.setText( it.preco.toString())

                binding.etDescricao.setText(it.descricao)

                imagemSelecionada = it.imagem

                if (it.imagem.isNotEmpty()) {

                    binding.imgProduto.setImageURI(Uri.parse(it.imagem))
                }

                binding.btnGuardar.text = "Atualizar Produto"
            }
        }

        // GUARDAR

        binding.btnGuardar.setOnClickListener {

            if (produtoId == -1) {
                guardarProduto()
            } else {
                atualizarProduto()
            }
        }
    }

    // GUARDAR PRODUTO

    private fun guardarProduto() {

        val produto = validarCampos() ?: return

        database.produtoDao().inserir(produto)

        abrirLista("✅ Produto adicionado com sucesso!")
    }

    // ATUALIZAR PRODUTO

    private fun atualizarProduto() {

        val produto = validarCampos() ?: return

        database.produtoDao().atualizar(produto.copy(id = produtoId))

        abrirLista("✅ Produto atualizado com sucesso!")
    }

    // VALIDAÇÃO

    private fun validarCampos(): ProdutoModel? {

        val nome = binding.etNome.text.toString().trim()

        val categoria = binding.spCategoria.text.toString().trim()

        val quantidadeTexto = binding.etQuantidade.text.toString().trim()

        val precoTexto = binding.etPreco.text.toString().trim()

        val descricao = binding.etDescricao.text.toString().trim()

        if (nome.isEmpty()) {

            binding.etNome.error = "Introduza o nome do produto."

            binding.etNome.requestFocus()

            return null
        }

        if (categoria.isEmpty()) {

            binding.spCategoria.error = "Selecione uma categoria."

            binding.spCategoria.requestFocus()

            return null
        }

        if (categoria !in categoriasValidas()) {

            binding.spCategoria.error = "Selecione uma categoria da lista."

            binding.spCategoria.requestFocus()

            return null
        }

        if (quantidadeTexto.isEmpty()) {

            binding.etQuantidade.error = "Introduza a quantidade."

            binding.etQuantidade.requestFocus()

            return null
        }

        if (precoTexto.isEmpty()) {

            binding.etPreco.error = "Introduza o preço."

            binding.etPreco.requestFocus()

            return null
        }

        val quantidade = quantidadeTexto.toIntOrNull()

        if (quantidade == null) {

            binding.etQuantidade.error = "Quantidade inválida."

            return null
        }

        if (quantidade < 0) {

            binding.etQuantidade.error = "A quantidade deve ser igual ou superior a 0."

            binding.etQuantidade.requestFocus()

            return null
        }

        // Aceitar 12.50 ou 12,50

        val preco = precoTexto .replace(",", ".")
                .toDoubleOrNull()

        if (preco == null || !preco.isFinite()) {

            binding.etPreco.error = "Preço inválido."

            return null
        }

        if (preco <= 0) {

            binding.etPreco.error = "O preço deve ser superior a 0."

            binding.etPreco.requestFocus()

            return null
        }

        return ProdutoModel(
            nome = nome,
            categoria = categoria,
            quantidade = quantidade,
            preco = preco,
            descricao = descricao,
            imagem = imagemSelecionada
        )
    }

    // CATEGORIAS VÁLIDAS

    private fun categoriasValidas(): List<String> =
        listOf(
            "Flores",
            "Plantas",
            "Vasos",
            "Decoração"
        )

    // VOLTAR À LISTA

    private fun abrirLista(mensagem: String) {

        val intent = Intent(this,ListaProdutosActivity::class.java)

        intent.putExtra("mensagem",mensagem)

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(intent)

        finish()
    }
}