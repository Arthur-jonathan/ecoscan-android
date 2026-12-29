package br.fatecgru.ecoscan;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

import java.util.List;

import br.fatecgru.ecoscan.adapter.ProdutoAdapter;
import br.fatecgru.ecoscan.database.DatabaseHelper;
import br.fatecgru.ecoscan.model.Produto;

public class MainActivity extends AppCompatActivity {

    private TextView txtContador;
    private MaterialButton btnEscanear;
    private EditText edtBusca;
    private MaterialButton btnBuscar;
    private RecyclerView recyclerViewProdutos;
    private ExtendedFloatingActionButton fabCadastrar;

    private DatabaseHelper databaseHelper;
    private ProdutoAdapter adapter;
    
    // Variável para guardar referência ao campo de código de barras enquanto o Dialog está aberto
    private EditText currentDialogEdtCodigo;

    // ZXing Scanner para busca na lista principal
    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(
            new ScanContract(),
            result -> {
                if (result.getContents() == null) {
                    Toast.makeText(this, "Leitura cancelada", Toast.LENGTH_SHORT).show();
                } else {
                    String codigoLido = result.getContents();
                    processarBuscaPorCodigo(codigoLido);
                }
            });

    // ZXing Scanner EXCLUSIVO para preencher o campo do Dialog de Teste
    private final ActivityResultLauncher<ScanOptions> barcodeDialogLauncher = registerForActivityResult(
            new ScanContract(),
            result -> {
                if (result.getContents() == null) {
                    Toast.makeText(this, "Leitura cancelada", Toast.LENGTH_SHORT).show();
                } else {
                    if (currentDialogEdtCodigo != null) {
                        currentDialogEdtCodigo.setText(result.getContents());
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);
        bindViews();
        setupRecyclerView();
        setupListeners();
        
        atualizarContadorAoVivo();
    }

    private void bindViews() {
        txtContador = findViewById(R.id.txtContador);
        btnEscanear = findViewById(R.id.btnEscanear);
        edtBusca = findViewById(R.id.edtBusca);
        btnBuscar = findViewById(R.id.btnBuscar);
        recyclerViewProdutos = findViewById(R.id.recyclerViewProdutos);
        fabCadastrar = findViewById(R.id.fabCadastrar);
    }

    private void setupRecyclerView() {
        recyclerViewProdutos.setLayoutManager(new LinearLayoutManager(this));
        List<Produto> produtos = databaseHelper.listarTodosProdutos();
        adapter = new ProdutoAdapter(produtos, produto -> abrirDiagnostico(produto));
        recyclerViewProdutos.setAdapter(adapter);
    }

    private void setupListeners() {
        btnEscanear.setOnClickListener(v -> {
            ScanOptions options = new ScanOptions();
            options.setPrompt("Aponte para o código de barras do produto");
            options.setBeepEnabled(true);
            options.setOrientationLocked(false);
            options.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
            barcodeLauncher.launch(options);
        });

        btnBuscar.setOnClickListener(v -> {
            String query = edtBusca.getText().toString().trim();
            if (TextUtils.isEmpty(query)) {
                adapter.setProdutos(databaseHelper.listarTodosProdutos());
                return;
            }

            Produto p = databaseHelper.buscarPorCodigoBarras(query);
            if (p != null) {
                abrirDiagnostico(p);
            } else {
                List<Produto> resultados = databaseHelper.buscarPorTermo(query);
                if (resultados.isEmpty()) {
                    Toast.makeText(this, "Nenhum produto encontrado.", Toast.LENGTH_SHORT).show();
                } else {
                    adapter.setProdutos(resultados);
                }
            }
        });

        // O FAB abre a criação de um novo Produto ao vivo na feira para testar o Motor de Regras
        fabCadastrar.setOnClickListener(v -> abrirDialogCadastroRapido(null, "", "", "", ""));
    }

    private void processarBuscaPorCodigo(String codigoBarras) {
        Produto p = databaseHelper.buscarPorCodigoBarras(codigoBarras);
        if (p != null) {
            abrirDiagnostico(p);
        } else {
            // Oferece teste ao vivo do motor de regras!
            new AlertDialog.Builder(this)
                    .setTitle("Produto não encontrado localmente")
                    .setMessage("O código " + codigoBarras + " não está na base. Deseja buscar as informações automaticamente na internet (Open Food Facts)?")
                    .setPositiveButton("Sim, Buscar Online", (dialog, which) -> buscarNaInternet(codigoBarras))
                    .setNegativeButton("Preencher Manualmente", (dialog, which) -> abrirDialogCadastroRapido(codigoBarras, "", "", "", ""))
                    .show();
        }
    }

    /**
     * Bate na API mundial da Open Food Facts para tentar preencher os dados do produto automaticamente.
     */
    private void buscarNaInternet(String codigoBarras) {
        Toast.makeText(this, "Buscando dados na internet... Aguarde!", Toast.LENGTH_LONG).show();
        
        br.fatecgru.ecoscan.utils.OpenFoodFactsAPI.buscarProduto(codigoBarras, new br.fatecgru.ecoscan.utils.OpenFoodFactsAPI.ProductCallback() {
            @Override
            public void onSuccess(String nome, String marca, String ingredientes, String embalagem) {
                Toast.makeText(MainActivity.this, "Dados encontrados!", Toast.LENGTH_SHORT).show();
                // Abre o dialog já com os dados preenchidos pela internet!
                abrirDialogCadastroRapido(codigoBarras, nome, marca, ingredientes, embalagem);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(MainActivity.this, message + " Você terá que preencher manualmente.", Toast.LENGTH_LONG).show();
                // Abre o dialog vazio
                abrirDialogCadastroRapido(codigoBarras, "", "", "", "");
            }
        });
    }

    private void abrirDiagnostico(Produto produto) {
        // Registra o scan para o contador da mostra
        databaseHelper.registrarScanVisitante();
        atualizarContadorAoVivo();
        
        Intent intent = new Intent(this, DiagnosticoActivity.class);
        intent.putExtra("PRODUTO", produto);
        startActivity(intent);
    }

    private void atualizarContadorAoVivo() {
        int total = databaseHelper.obterTotalScansRealizados();
        txtContador.setText("Visitantes atendidos no estande: " + total);
    }

    /**
     * Dialog interativo que prova para os avaliadores que o App tem Inteligência.
     * Eles digitam os ingredientes e o sistema calcula a nota (A a E) sozinho!
     */
    private void abrirDialogCadastroRapido(String codigoPreenchido, String nomePreenchido, String marcaPreenchida, String ingredientesPreenchidos, String embalagemPreenchida) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_novo_produto, null);
        builder.setView(dialogView);

        EditText edtCodigo = dialogView.findViewById(R.id.dlgEdtCodigo);
        currentDialogEdtCodigo = edtCodigo; // Guarda referência para preencher quando a câmera voltar

        // Permite clicar no ícone da câmera ao lado do campo para escanear
        TextInputLayout inputLayoutCodigo = dialogView.findViewById(R.id.inputLayoutCodigo);
        if (inputLayoutCodigo != null) {
            inputLayoutCodigo.setEndIconOnClickListener(v -> {
                ScanOptions options = new ScanOptions();
                options.setPrompt("Aponte para o código de barras do produto");
                options.setBeepEnabled(true);
                options.setOrientationLocked(false);
                options.setCaptureActivity(com.journeyapps.barcodescanner.CaptureActivity.class);
                barcodeDialogLauncher.launch(options);
            });
        }

        EditText edtNome = dialogView.findViewById(R.id.dlgEdtNome);
        EditText edtMarca = dialogView.findViewById(R.id.dlgEdtMarca);
        Spinner spinnerCategoria = dialogView.findViewById(R.id.dlgSpinnerCategoria);
        EditText edtIngredientes = dialogView.findViewById(R.id.dlgEdtIngredientes);
        EditText edtEmbalagem = dialogView.findViewById(R.id.dlgEdtEmbalagem);
        EditText edtAlternativa = dialogView.findViewById(R.id.dlgEdtAlternativa);

        // Preenche com os dados que vieram (da API da internet ou apenas o código lido da câmera)
        if (codigoPreenchido != null) edtCodigo.setText(codigoPreenchido);
        if (nomePreenchido != null && !nomePreenchido.isEmpty()) edtNome.setText(nomePreenchido);
        if (marcaPreenchida != null && !marcaPreenchida.isEmpty()) edtMarca.setText(marcaPreenchida);
        if (ingredientesPreenchidos != null && !ingredientesPreenchidos.isEmpty()) edtIngredientes.setText(ingredientesPreenchidos);
        if (embalagemPreenchida != null && !embalagemPreenchida.isEmpty()) edtEmbalagem.setText(embalagemPreenchida);

        // Configura Categorias Base suportadas pelo Motor de Regras
        String[] categorias = {"Bebidas (Sucos)", "Alimentos", "Cosméticos", "Limpeza"};
        ArrayAdapter<String> adapterCat = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapterCat);

        builder.setPositiveButton("Analisar e Salvar", (dialog, which) -> {
            String codigo = edtCodigo.getText().toString().trim();
            if (codigo.isEmpty()) codigo = "TEMP" + System.currentTimeMillis();
            
            String nome = edtNome.getText().toString().trim();
            String marca = edtMarca.getText().toString().trim();
            String cat = spinnerCategoria.getSelectedItem().toString();
            String ingredientes = edtIngredientes.getText().toString().trim();
            String embalagem = edtEmbalagem.getText().toString().trim();
            String alternativa = edtAlternativa.getText().toString().trim();

            if (nome.isEmpty() || ingredientes.isEmpty()) {
                Toast.makeText(this, "Nome e Ingredientes são obrigatórios para a análise!", Toast.LENGTH_LONG).show();
                return;
            }

            // O CONSTRUTOR ACIONA O MOTOR DE REGRAS E CALCULA AS NOTAS!
            Produto novoProduto = new Produto(codigo, nome, marca, cat, ingredientes, embalagem, alternativa);
            
            databaseHelper.inserirProduto(novoProduto);
            adapter.setProdutos(databaseHelper.listarTodosProdutos());
            
            Toast.makeText(this, "Análise concluída pelo Motor!", Toast.LENGTH_SHORT).show();
            abrirDiagnostico(novoProduto);
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null && databaseHelper != null) {
            if (TextUtils.isEmpty(edtBusca.getText().toString().trim())) {
                adapter.setProdutos(databaseHelper.listarTodosProdutos());
            }
            atualizarContadorAoVivo();
        }
    }
}
