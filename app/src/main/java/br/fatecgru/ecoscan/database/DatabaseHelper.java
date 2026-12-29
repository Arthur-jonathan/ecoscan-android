package br.fatecgru.ecoscan.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

import br.fatecgru.ecoscan.model.Produto;

/**
 * Gerenciador do Banco de Dados SQLite do EcoScan.
 * Contém a Tabela de Produtos (com Auto-Avaliação) e Tabela de Histórico de Scans.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EcoScanDB.db";
    private static final int DATABASE_VERSION = 2; // Atualizado para nova estrutura

    // Tabela de Produtos
    public static final String TABLE_PRODUTOS = "tb_produtos";
    public static final String COL_ID = "id";
    public static final String COL_CODIGO = "codigo_barras";
    public static final String COL_NOME = "nome";
    public static final String COL_MARCA = "marca";
    public static final String COL_CATEGORIA = "categoria";
    public static final String COL_INGREDIENTES = "ingredientes";
    public static final String COL_EMBALAGEM = "embalagem";
    public static final String COL_NOTA_SAUDE = "nota_saude";
    public static final String COL_NOTA_AMBIENTAL = "nota_ambiental";
    public static final String COL_PTS_SAUDE = "pontuacao_saude";
    public static final String COL_PTS_AMBIENTAL = "pontuacao_ambiental";
    public static final String COL_PTS_GERAL = "pontuacao_geral";
    public static final String COL_GW_NIVEL = "greenwashing_nivel";
    public static final String COL_GW_EXP = "greenwashing_explicacao";
    public static final String COL_ALTERNATIVA = "alternativa_sustentavel";

    // Tabela de Histórico (Contador da Feira)
    public static final String TABLE_HISTORICO = "tb_historico_scans";
    public static final String COL_HIST_ID = "id";
    public static final String COL_HIST_TIMESTAMP = "timestamp_scan";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Criar Tabela Produtos
        String createTableProdutos = "CREATE TABLE " + TABLE_PRODUTOS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CODIGO + " TEXT UNIQUE, " +
                COL_NOME + " TEXT, " +
                COL_MARCA + " TEXT, " +
                COL_CATEGORIA + " TEXT, " +
                COL_INGREDIENTES + " TEXT, " +
                COL_EMBALAGEM + " TEXT, " +
                COL_NOTA_SAUDE + " TEXT, " +
                COL_NOTA_AMBIENTAL + " TEXT, " +
                COL_PTS_SAUDE + " INTEGER, " +
                COL_PTS_AMBIENTAL + " INTEGER, " +
                COL_PTS_GERAL + " INTEGER, " +
                COL_GW_NIVEL + " TEXT, " +
                COL_GW_EXP + " TEXT, " +
                COL_ALTERNATIVA + " TEXT)";
        db.execSQL(createTableProdutos);

        // Criar Tabela Histórico
        String createTableHistorico = "CREATE TABLE " + TABLE_HISTORICO + " (" +
                COL_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HIST_TIMESTAMP + " DATETIME DEFAULT CURRENT_TIMESTAMP)";
        db.execSQL(createTableHistorico);

        // Inserir os 6 produtos da dinâmica (Prateleira Misteriosa)
        inserirMocksDaFeira(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUTOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HISTORICO);
        onCreate(db);
    }

    /**
     * Cadastra 6 produtos (3 pares de Mocinho vs. Vilão) para demonstrar as
     * capacidades analíticas do motor de regras.
     */
    private void inserirMocksDaFeira(SQLiteDatabase db) {
        
        // PAR 1: Bebidas (Sucos)
        Produto p1 = new Produto("789001", "Néctar de Uva Caixinha Fit", "FalsyJuice", "Bebidas (Sucos)", 
                                 "Água, suco concentrado de uva (20%), xarope de milho rico em frutose, açúcar, aromatizante artificial, corante caramelo IV, sódio.", 
                                 "Caixinha Multicamadas (Tetra Pak) com canudo de plástico embalado em plástico.", 
                                 "Troque por suco 100% integral em garrafa de vidro.");
                                 
        Produto p2 = new Produto("789002", "Suco de Uva 100% Integral", "Videira Orgânica", "Bebidas (Sucos)", 
                                 "Suco de uva integral orgânico.", 
                                 "Garrafa de Vidro 1L reciclável e tampa de metal.", 
                                 "Ótima escolha! Produto livre de aditivos e em embalagem sustentável.");

        // PAR 2: Alimentos (Barras)
        Produto p3 = new Produto("789003", "Barra de Cereal Fit Chocolate", "EnganaBem", "Alimentos", 
                                 "Flocos de milho, xarope de glicose, óleo de palma, açúcar invertido, aromatizante artificial, lecitina de soja.", 
                                 "Embalagem plástica metalizada de uso único.", 
                                 "Troque por frutas in-natura, castanhas a granel ou faça sua própria barra de aveia em casa.");

        Produto p4 = new Produto("789004", "Aveia em Flocos Orgânica", "TerraBoa", "Alimentos", 
                                 "Aveia em flocos orgânica integral.", 
                                 "Caixa de papel kraft 100% biodegradável e reciclável.", 
                                 "Ótima escolha! Alimento íntegro e embalagem amiga do meio ambiente.");

        // PAR 3: Cosméticos (Higiene)
        Produto p5 = new Produto("789005", "Sabonete Líquido Ervas Bio", "NatureFake", "Cosméticos", 
                                 "Água, lauril sulfato de sódio, triclosan, parabeno, microplástico esfoliante, fragrância artificial, corante verde.", 
                                 "Frasco de polietileno de uso único com válvula pump.", 
                                 "Troque por sabonetes artesanais em barra feitos com glicerina vegetal e óleos essenciais.");

        Produto p6 = new Produto("789006", "Xampu Sólido Natural", "EcoVida", "Cosméticos", 
                                 "Manteiga de karité, óleo de coco, argila verde, óleos essenciais naturais.", 
                                 "Caixa de papel celulose zero plástico.", 
                                 "Ótima escolha! Cosméticos sólidos não transportam água e eliminam o frasco plástico.");

        // Inserção direta utilizando o db aberto
        inserirProdutoInterno(db, p1);
        inserirProdutoInterno(db, p2);
        inserirProdutoInterno(db, p3);
        inserirProdutoInterno(db, p4);
        inserirProdutoInterno(db, p5);
        inserirProdutoInterno(db, p6);
    }

    private void inserirProdutoInterno(SQLiteDatabase db, Produto p) {
        ContentValues values = new ContentValues();
        values.put(COL_CODIGO, p.getCodigoBarras());
        values.put(COL_NOME, p.getNome());
        values.put(COL_MARCA, p.getMarca());
        values.put(COL_CATEGORIA, p.getCategoria());
        values.put(COL_INGREDIENTES, p.getIngredientes());
        values.put(COL_EMBALAGEM, p.getEmbalagem());
        values.put(COL_NOTA_SAUDE, p.getNotaSaude());
        values.put(COL_NOTA_AMBIENTAL, p.getNotaAmbiental());
        values.put(COL_PTS_SAUDE, p.getPontuacaoSaude());
        values.put(COL_PTS_AMBIENTAL, p.getPontuacaoAmbiental());
        values.put(COL_PTS_GERAL, p.getPontuacaoGeral());
        values.put(COL_GW_NIVEL, p.getNivelGreenwashing());
        values.put(COL_GW_EXP, p.getExplicacaoGreenwashing());
        values.put(COL_ALTERNATIVA, p.getAlternativaSustentavel());
        db.insert(TABLE_PRODUTOS, null, values);
    }

    // ==========================================
    //           MÉTODOS CRUD PÚBLICOS
    // ==========================================

    public long inserirProduto(Produto p) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CODIGO, p.getCodigoBarras());
        values.put(COL_NOME, p.getNome());
        values.put(COL_MARCA, p.getMarca());
        values.put(COL_CATEGORIA, p.getCategoria());
        values.put(COL_INGREDIENTES, p.getIngredientes());
        values.put(COL_EMBALAGEM, p.getEmbalagem());
        values.put(COL_NOTA_SAUDE, p.getNotaSaude());
        values.put(COL_NOTA_AMBIENTAL, p.getNotaAmbiental());
        values.put(COL_PTS_SAUDE, p.getPontuacaoSaude());
        values.put(COL_PTS_AMBIENTAL, p.getPontuacaoAmbiental());
        values.put(COL_PTS_GERAL, p.getPontuacaoGeral());
        values.put(COL_GW_NIVEL, p.getNivelGreenwashing());
        values.put(COL_GW_EXP, p.getExplicacaoGreenwashing());
        values.put(COL_ALTERNATIVA, p.getAlternativaSustentavel());
        
        long id = db.insert(TABLE_PRODUTOS, null, values);
        db.close();
        return id;
    }

    public Produto buscarPorCodigoBarras(String codigoBarras) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUTOS, null, COL_CODIGO + "=?",
                new String[]{codigoBarras}, null, null, null);

        Produto produto = null;
        if (cursor != null && cursor.moveToFirst()) {
            produto = cursorToProduto(cursor);
            cursor.close();
        }
        db.close();
        return produto;
    }

    public List<Produto> buscarPorTermo(String termo) {
        List<Produto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUTOS, null, COL_NOME + " LIKE ? OR " + COL_CODIGO + " LIKE ?",
                new String[]{"%" + termo + "%", "%" + termo + "%"}, null, null, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    lista.add(cursorToProduto(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        return lista;
    }

    public List<Produto> listarTodosProdutos() {
        List<Produto> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PRODUTOS, null, null, null, null, null, null);

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    lista.add(cursorToProduto(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        db.close();
        return lista;
    }

    // --- MÉTODOS DE HISTÓRICO (Contador da Feira) ---

    public void registrarScanVisitante() {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        // timestamp é automático
        db.insert(TABLE_HISTORICO, null, values);
        db.close();
    }

    public int obterTotalScansRealizados() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_HISTORICO, null);
        int total = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                total = cursor.getInt(0);
            }
            cursor.close();
        }
        db.close();
        return total;
    }

    // --- UTILITÁRIO ---

    private Produto cursorToProduto(Cursor cursor) {
        Produto p = new Produto();
        p.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)));
        p.setCodigoBarras(cursor.getString(cursor.getColumnIndexOrThrow(COL_CODIGO)));
        p.setNome(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOME)));
        p.setMarca(cursor.getString(cursor.getColumnIndexOrThrow(COL_MARCA)));
        p.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORIA)));
        p.setIngredientes(cursor.getString(cursor.getColumnIndexOrThrow(COL_INGREDIENTES)));
        p.setEmbalagem(cursor.getString(cursor.getColumnIndexOrThrow(COL_EMBALAGEM)));
        p.setNotaSaude(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTA_SAUDE)));
        p.setNotaAmbiental(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTA_AMBIENTAL)));
        p.setPontuacaoSaude(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PTS_SAUDE)));
        p.setPontuacaoAmbiental(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PTS_AMBIENTAL)));
        p.setPontuacaoGeral(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PTS_GERAL)));
        p.setNivelGreenwashing(cursor.getString(cursor.getColumnIndexOrThrow(COL_GW_NIVEL)));
        p.setExplicacaoGreenwashing(cursor.getString(cursor.getColumnIndexOrThrow(COL_GW_EXP)));
        p.setAlternativaSustentavel(cursor.getString(cursor.getColumnIndexOrThrow(COL_ALTERNATIVA)));
        return p;
    }
}
