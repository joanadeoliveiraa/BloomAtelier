package com.example.bloomatelier.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface ProdutoDao {

    // ===========================
    // CRUD
    // ===========================

    @Insert
    fun inserir(produto: ProdutoModel)

    @Update
    fun atualizar(produto: ProdutoModel)

    @Delete
    fun eliminar(produto: ProdutoModel)

    @Query("SELECT * FROM produtos ORDER BY nome ASC")
    fun listarTodos(): List<ProdutoModel>

    @Query("SELECT * FROM produtos WHERE id = :id")
    fun procurarPorId(id: Int): ProdutoModel?

    // ===========================
    // ORDENAÇÃO
    // ===========================

    @Query("SELECT * FROM produtos ORDER BY nome DESC")
    fun ordenarNomeDesc(): List<ProdutoModel>

    @Query("SELECT * FROM produtos ORDER BY preco ASC")
    fun ordenarPrecoAsc(): List<ProdutoModel>

    @Query("SELECT * FROM produtos ORDER BY preco DESC")
    fun ordenarPrecoDesc(): List<ProdutoModel>

    @Query("SELECT * FROM produtos ORDER BY quantidade ASC")
    fun ordenarStockAsc(): List<ProdutoModel>

    @Query("SELECT * FROM produtos ORDER BY quantidade DESC")
    fun ordenarStockDesc(): List<ProdutoModel>

    // ===========================
    // PESQUISA
    // ===========================

    @Query("""
        SELECT *
        FROM produtos
        WHERE nome LIKE '%' || :texto || '%'
           OR categoria LIKE '%' || :texto || '%'
        ORDER BY nome ASC
    """)
    fun pesquisar(texto: String): List<ProdutoModel>

    @Query("""
        SELECT *
        FROM produtos
        WHERE categoria = :categoria
          AND (
                nome LIKE '%' || :texto || '%'
             OR categoria LIKE '%' || :texto || '%'
          )
        ORDER BY nome ASC
    """)
    fun pesquisarPorCategoria(
        texto: String,
        categoria: String
    ): List<ProdutoModel>

    @Query("""
        SELECT *
        FROM produtos
        WHERE categoria = :categoria
        ORDER BY nome ASC
    """)
    fun listarPorCategoria(categoria: String): List<ProdutoModel>

    // ===========================
    // ESTATÍSTICAS
    // ===========================

    @Query("SELECT COUNT(*) FROM produtos")
    fun contarProdutos(): Int

    @Query("SELECT COUNT(DISTINCT categoria) FROM produtos")
    fun contarCategorias(): Int

    @Query("SELECT COUNT(*) FROM produtos WHERE quantidade > 0 AND quantidade <= 5")
    fun contarStockBaixo(): Int

    @Query("SELECT COUNT(*) FROM produtos WHERE quantidade = 0")
    fun contarSemStock(): Int

    @Query("SELECT SUM(preco * quantidade) FROM produtos")
    fun calcularValorInventario(): Double?

    // ===========================
    // VALOR POR CATEGORIA
    // ===========================

    @Query("""
        SELECT SUM(preco * quantidade)
        FROM produtos
        WHERE categoria = :categoria
    """)
    fun valorCategoria(categoria: String): Double?

    // ===========================
    // ALERTAS
    // ===========================

    @Query("""
        SELECT *
        FROM produtos
        WHERE quantidade > 0 AND quantidade <= 5
        ORDER BY quantidade ASC
    """)
    fun produtosStockBaixo(): List<ProdutoModel>

    @Query("""
        SELECT *
        FROM produtos
        WHERE quantidade = 0
        ORDER BY nome ASC
    """)
    fun produtosSemStock(): List<ProdutoModel>

    // ===========================
    // DESTAQUES
    // ===========================

    @Query("""
        SELECT *
        FROM produtos
        ORDER BY preco DESC
        LIMIT 1
    """)
    fun produtoMaisCaro(): ProdutoModel?

    @Query("""
        SELECT *
        FROM produtos
        ORDER BY quantidade DESC
        LIMIT 1
    """)
    fun produtoMaiorStock(): ProdutoModel?
}