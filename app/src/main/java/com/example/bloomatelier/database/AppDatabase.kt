package com.example.bloomatelier.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.bloomatelier.R

/**
 * Base de dados da aplicação Bloom Atelier.
 *
 * Esta classe é responsável por criar e gerir a base de dados Room.
 */
@Database(
    entities = [ProdutoModel::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    /**
     * Disponibiliza o acesso ao DAO dos produtos.
     */
    abstract fun produtoDao(): ProdutoDao

    companion object {

        /**
         * Instância única da base de dados.
         * Evita criar várias ligações à mesma base de dados.
         */
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Obtém a instância da base de dados.
         * Se ainda não existir, cria-a.
         */
        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "bloom_atelier.db"
                )
                    // Permite operações na thread principal.
                    // Apenas recomendado para este projeto académico.
                    .allowMainThreadQueries()
                    .build()

                INSTANCE = instance

                // ============================================================
                // INSERIR PRODUTOS INICIAIS
                // ============================================================

                inserirProdutosIniciais(context, instance)

                instance
            }
        }

        // ============================================================
        // INSERIR PRODUTOS INICIAIS
        // ============================================================

        private fun inserirProdutosIniciais(
            context: Context,
            database: AppDatabase
        ) {

            val dao = database.produtoDao()

            // Obtém os nomes dos produtos que já existem.
            // Evita inserir produtos duplicados sempre que a aplicação
            // é iniciada.

            val produtosExistentes =
                dao.listarTodos()
                    .map { it.nome }
                    .toSet()

            // ============================================================
            // LISTA DE PRODUTOS DO INVENTÁRIO
            // ============================================================

            val produtos = listOf(

                // ========================================================
                // FLORES
                // ========================================================

                ProdutoModel(
                    nome = "Rosa Vermelha",
                    categoria = "Flores",
                    quantidade = 25,
                    preco = 3.50,
                    descricao = "Rosa vermelha fresca.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.rosas}"
                ),

                ProdutoModel(
                    nome = "Tulipa",
                    categoria = "Flores",
                    quantidade = 30,
                    preco = 2.00,
                    descricao = "Tulipa fresca.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.tulipas}"
                ),

                ProdutoModel(
                    nome = "Orquídea",
                    categoria = "Flores",
                    quantidade = 12,
                    preco = 18.50,
                    descricao = "Orquídea decorativa.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.orquideas}"
                ),

                ProdutoModel(
                    nome = "Girassol",
                    categoria = "Flores",
                    quantidade = 20,
                    preco = 3.25,
                    descricao = "Girassol fresco.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.girassol}"
                ),

                ProdutoModel(
                    nome = "Peónia",
                    categoria = "Flores",
                    quantidade = 15,
                    preco = 5.50,
                    descricao = "Peónia fresca.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.peonias}"
                ),

                // ========================================================
                // PLANTAS
                // ========================================================

                ProdutoModel(
                    nome = "Monstera",
                    categoria = "Plantas",
                    quantidade = 8,
                    preco = 24.90,
                    descricao = "Monstera decorativa para interiores.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.monstera}"
                ),

                ProdutoModel(
                    nome = "Ficus",
                    categoria = "Plantas",
                    quantidade = 10,
                    preco = 19.90,
                    descricao = "Ficus decorativo.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.ficus}"
                ),

                ProdutoModel(
                    nome = "Cacto",
                    categoria = "Plantas",
                    quantidade = 18,
                    preco = 7.50,
                    descricao = "Cacto decorativo.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.cacto}"
                ),

                ProdutoModel(
                    nome = "Lírio da Paz",
                    categoria = "Plantas",
                    quantidade = 9,
                    preco = 16.90,
                    descricao = "Lírio da Paz decorativo.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.liriopaz}"
                ),

                // ========================================================
                // VASOS
                // ========================================================

                ProdutoModel(
                    nome = "Cerâmica",
                    categoria = "Vasos",
                    quantidade = 6,
                    preco = 14.90,
                    descricao = "Vaso em cerâmica.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.vasoceramica}"
                ),

                ProdutoModel(
                    nome = "Cimento",
                    categoria = "Vasos",
                    quantidade = 7,
                    preco = 12.50,
                    descricao = "Vaso em cimento.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.vasocimento}"
                ),

                ProdutoModel(
                    nome = "Vidro",
                    categoria = "Vasos",
                    quantidade = 5,
                    preco = 18.00,
                    descricao = "Vaso em vidro.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.jarra}"
                ),

                ProdutoModel(
                    nome = "Terracota",
                    categoria = "Vasos",
                    quantidade = 8,
                    preco = 11.90,
                    descricao = "Vaso em terracota.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.vasoterracota}"
                ),

                // ========================================================
                // DECORAÇÃO
                // ========================================================

                ProdutoModel(
                    nome = "Velas",
                    categoria = "Decoração",
                    quantidade = 20,
                    preco = 6.50,
                    descricao = "Velas decorativas.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.velasdecorativas}"
                ),

                ProdutoModel(
                    nome = "Cestos",
                    categoria = "Decoração",
                    quantidade = 10,
                    preco = 15.90,
                    descricao = "Cestos decorativos.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.vasosbabu}"
                ),

                ProdutoModel(
                    nome = "Fitas",
                    categoria = "Decoração",
                    quantidade = 25,
                    preco = 2.75,
                    descricao = "Fitas para decoração floral.",
                    imagem = ""
                ),

                ProdutoModel(
                    nome = "Musgo Decorativo",
                    categoria = "Decoração",
                    quantidade = 14,
                    preco = 4.90,
                    descricao = "Musgo decorativo para arranjos.",
                    imagem = "android.resource://${context.packageName}/${R.drawable.musgodecorativo}"
                )
            )

            // ============================================================
            // ADICIONAR APENAS OS PRODUTOS QUE AINDA NÃO EXISTEM
            // ============================================================

            produtos
                .filter { produto ->
                    produto.nome !in produtosExistentes
                }
                .forEach { produto ->
                    dao.inserir(produto)
                }
        }
    }
}