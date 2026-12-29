package br.fatecgru.ecoscan;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import br.fatecgru.ecoscan.model.Produto;
import br.fatecgru.ecoscan.utils.AvaliadorCategoria;

/**
 * Tela de Diagnóstico.
 * Exibe a análise detalhada processada pelo Motor de Regras.
 */
public class DiagnosticoActivity extends AppCompatActivity {

    private TextView txtNomeDetalhe;
    private TextView txtMarcaDetalhe;
    private TextView txtNotaGeral;
    private MaterialCardView cardSeloGeral;

    private TextView txtNotaSaudeDetalhe;
    private ProgressBar progressSaude;
    private TextView txtIngredientes;

    private TextView txtNotaAmbientalDetalhe;
    private ProgressBar progressAmbiental;
    private TextView txtEmbalagem;

    private TextView txtNivelGreenwashing;
    private TextView txtExplicacaoGreenwashing;

    private TextView txtTituloComparacao;
    private TextView txtPadraoSaudavel;
    private TextView txtPadraoNaoSaudavel;
    
    private TextView txtAlternativa;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diagnostico);

        bindViews();

        // Recebe o objeto serializado enviado pela MainActivity
        Produto produto = (Produto) getIntent().getSerializableExtra("PRODUTO");

        if (produto != null) {
            exibirDiagnostico(produto);
        } else {
            Toast.makeText(this, "Erro ao carregar os dados do produto.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void bindViews() {
        txtNomeDetalhe = findViewById(R.id.txtNomeDetalhe);
        txtMarcaDetalhe = findViewById(R.id.txtMarcaDetalhe);
        
        txtNotaGeral = findViewById(R.id.txtNotaGeral);
        cardSeloGeral = findViewById(R.id.cardSeloGeral);

        txtNotaSaudeDetalhe = findViewById(R.id.txtNotaSaudeDetalhe);
        progressSaude = findViewById(R.id.progressSaude);
        txtIngredientes = findViewById(R.id.txtIngredientes);

        txtNotaAmbientalDetalhe = findViewById(R.id.txtNotaAmbientalDetalhe);
        progressAmbiental = findViewById(R.id.progressAmbiental);
        txtEmbalagem = findViewById(R.id.txtEmbalagem);

        txtNivelGreenwashing = findViewById(R.id.txtNivelGreenwashing);
        txtExplicacaoGreenwashing = findViewById(R.id.txtExplicacaoGreenwashing);

        txtTituloComparacao = findViewById(R.id.txtTituloComparacao);
        txtPadraoSaudavel = findViewById(R.id.txtPadraoSaudavel);
        txtPadraoNaoSaudavel = findViewById(R.id.txtPadraoNaoSaudavel);

        txtAlternativa = findViewById(R.id.txtAlternativa);
    }

    private void exibirDiagnostico(Produto produto) {
        // --- Cabeçalho ---
        txtNomeDetalhe.setText(produto.getNome());
        txtMarcaDetalhe.setText(produto.getMarca() + " | " + produto.getCategoria());

        // --- Lógica da Nota Geral ---
        String notaGeralLetra = AvaliadorCategoria.calcularNotaLetra(produto.getPontuacaoGeral());
        txtNotaGeral.setText(notaGeralLetra);
        cardSeloGeral.setCardBackgroundColor(getCorDaNota(notaGeralLetra));

        // --- ODS 3: Saúde Humana ---
        txtNotaSaudeDetalhe.setText("Nota: " + produto.getNotaSaude());
        txtIngredientes.setText(produto.getIngredientes());
        progressSaude.setProgressTintList(ColorStateList.valueOf(getCorDaNota(produto.getNotaSaude())));
        progressSaude.setProgress(produto.getPontuacaoSaude()); // De 0 a 100

        // --- ODS 12: Impacto Ambiental ---
        txtNotaAmbientalDetalhe.setText("Nota: " + produto.getNotaAmbiental());
        txtEmbalagem.setText(produto.getEmbalagem());
        progressAmbiental.setProgressTintList(ColorStateList.valueOf(getCorDaNota(produto.getNotaAmbiental())));
        progressAmbiental.setProgress(produto.getPontuacaoAmbiental()); // De 0 a 100

        // --- Greenwashing ---
        txtNivelGreenwashing.setText("⚠️ Greenwashing: Nível " + produto.getNivelGreenwashing());
        txtExplicacaoGreenwashing.setText(produto.getExplicacaoGreenwashing());

        // --- Comparação da Categoria (Motor de Regras) ---
        txtTituloComparacao.setText("O que o EcoScan avalia em " + produto.getCategoria() + "?");
        txtPadraoSaudavel.setText("✅ Saudável: " + AvaliadorCategoria.obterPadraoSaudavel(produto.getCategoria()));
        txtPadraoNaoSaudavel.setText("❌ Não Saudável: " + AvaliadorCategoria.obterPadraoNaoSaudavel(produto.getCategoria()));

        // --- Troca Consciente ---
        txtAlternativa.setText(produto.getAlternativaSustentavel());
    }

    private int getCorDaNota(String nota) {
        if (nota == null) return Color.parseColor("#9E9E9E"); 
        switch (nota.toUpperCase()) {
            case "A":
            case "B":
                return Color.parseColor("#4CAF50"); // Verde
            case "C":
                return Color.parseColor("#FFC107"); // Amarelo
            case "D":
                return Color.parseColor("#FF9800"); // Laranja
            case "E":
                return Color.parseColor("#F44336"); // Vermelho
            default:
                return Color.parseColor("#9E9E9E"); 
        }
    }
}
