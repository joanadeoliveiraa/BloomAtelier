package com.example.bloomatelier.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade Produto.
 *
 * Esta classe representa a tabela "produtos" da base de dados Room.
 * Cada objeto ProdutoModel corresponde a um registo na tabela.
 */
@Entity(tableName = "produtos")
data class ProdutoModel(

    /**
     * Identificador único do produto.
     * É gerado automaticamente pela Room.
     */
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    /**
     * Nome do produto.
     * Exemplo: Rosa Vermelha.
     */
    val nome: String,

    /**
     * Categoria do produto.
     * Exemplos:
     * Flores
     * Plantas
     * Vasos
     * Acessórios Florais
     * Decoração
     */
    val categoria: String,

    /**
     * Quantidade disponível em stock.
     */
    val quantidade: Int,

    /**
     * Preço do produto.
     */
    val preco: Double,

    /**
     * Pequena descrição do produto.
     */
    val descricao: String,

    /**
     * Caminho (URI) da fotografia do produto.
     *
     * Para já ficará vazio ("").
     * Mais tarde será preenchido quando implementarmos
     * a seleção da imagem.
     */
    val imagem: String = ""
)