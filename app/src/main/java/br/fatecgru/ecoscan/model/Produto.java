package br.fatecgru.ecoscan.model;

import java.io.Serializable;
import br.fatecgru.ecoscan.utils.AvaliadorCategoria;

/**
 * Classe de modelo que representa um Produto no EcoScan.
 * Implementa Serializable para passar objetos inteiros entre Activities via Intent.
 */
public class Produto implements Serializable {

    private long id;
    private String codigoBarras;
    private String nome;
    private String marca;
    private String categoria;
    private String ingredientes;
    private String embalagem;
    private String alternativaSustentavel;

    // Atributos Calculados Automaticamente
    private String notaSaude;
    private String notaAmbiental;
    private int pontuacaoSaude;
    private int pontuacaoAmbiental;
    private int pontuacaoGeral;
    private String nivelGreenwashing;
    private String explicacaoGreenwashing;

    // Construtor vazio necessário para o SQLite cursorToProduto
    public Produto() {
    }

    /**
     * Construtor Inteligente!
     * Ao instanciar um produto passando os dados brutos, o Motor de Regras (AvaliadorCategoria)
     * é acionado automaticamente para preencher todas as notas e alertas sem precisar de textão no banco.
     */
    public Produto(String codigoBarras, String nome, String marca, String categoria, 
                   String ingredientes, String embalagem, String alternativaSustentavel) {
        this.codigoBarras = codigoBarras;
        this.nome = nome;
        this.marca = marca;
        this.categoria = categoria;
        this.ingredientes = ingredientes;
        this.embalagem = embalagem;

        // --- Auto-Avaliação via Motor de Regras ---
        
        // 1. Calcula as pontuações numéricas (0 a 100)
        this.pontuacaoSaude = AvaliadorCategoria.calcularPontuacaoSaude(ingredientes);
        this.pontuacaoAmbiental = AvaliadorCategoria.calcularPontuacaoAmbiental(ingredientes, embalagem);
        this.pontuacaoGeral = (this.pontuacaoSaude + this.pontuacaoAmbiental) / 2;

        // 2. Converte para Notas (A a E)
        this.notaSaude = AvaliadorCategoria.calcularNotaLetra(this.pontuacaoSaude);
        this.notaAmbiental = AvaliadorCategoria.calcularNotaLetra(this.pontuacaoAmbiental);

        // 3. Detecta Greenwashing
        String[] gw = AvaliadorCategoria.detectarGreenwashing(nome, ingredientes, embalagem);
        this.nivelGreenwashing = gw[0];
        this.explicacaoGreenwashing = gw[1];
        
        // 4. Gera Alternativa Sustentável Automática (se o usuário ou API não preencher)
        if (alternativaSustentavel == null || alternativaSustentavel.trim().isEmpty() || alternativaSustentavel.contains("Nenhuma alternativa específica")) {
            this.alternativaSustentavel = AvaliadorCategoria.sugerirAlternativa(categoria, this.pontuacaoGeral);
        } else {
            this.alternativaSustentavel = alternativaSustentavel;
        }
    }

    // --- Getters e Setters ---

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getCodigoBarras() { return codigoBarras; }
    public void setCodigoBarras(String codigoBarras) { this.codigoBarras = codigoBarras; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public String getIngredientes() { return ingredientes; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }

    public String getEmbalagem() { return embalagem; }
    public void setEmbalagem(String embalagem) { this.embalagem = embalagem; }

    public String getAlternativaSustentavel() { return alternativaSustentavel; }
    public void setAlternativaSustentavel(String alternativaSustentavel) { this.alternativaSustentavel = alternativaSustentavel; }

    public String getNotaSaude() { return notaSaude; }
    public void setNotaSaude(String notaSaude) { this.notaSaude = notaSaude; }

    public String getNotaAmbiental() { return notaAmbiental; }
    public void setNotaAmbiental(String notaAmbiental) { this.notaAmbiental = notaAmbiental; }

    public int getPontuacaoSaude() { return pontuacaoSaude; }
    public void setPontuacaoSaude(int pontuacaoSaude) { this.pontuacaoSaude = pontuacaoSaude; }

    public int getPontuacaoAmbiental() { return pontuacaoAmbiental; }
    public void setPontuacaoAmbiental(int pontuacaoAmbiental) { this.pontuacaoAmbiental = pontuacaoAmbiental; }

    public int getPontuacaoGeral() { return pontuacaoGeral; }
    public void setPontuacaoGeral(int pontuacaoGeral) { this.pontuacaoGeral = pontuacaoGeral; }

    public String getNivelGreenwashing() { return nivelGreenwashing; }
    public void setNivelGreenwashing(String nivelGreenwashing) { this.nivelGreenwashing = nivelGreenwashing; }

    public String getExplicacaoGreenwashing() { return explicacaoGreenwashing; }
    public void setExplicacaoGreenwashing(String explicacaoGreenwashing) { this.explicacaoGreenwashing = explicacaoGreenwashing; }

    @Override
    public String toString() {
        return nome + " (" + marca + ")";
    }
}
