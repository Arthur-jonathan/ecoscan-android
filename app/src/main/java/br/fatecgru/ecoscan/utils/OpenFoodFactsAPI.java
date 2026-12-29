package br.fatecgru.ecoscan.utils;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Utilitário para buscar dados de produtos automaticamente via código de barras
 * consumindo a API mundial e gratuita do Open Food Facts.
 */
public class OpenFoodFactsAPI {

    public interface ProductCallback {
        void onSuccess(String nome, String marca, String ingredientes, String embalagem);
        void onError(String message);
    }

    public static void buscarProduto(String barcode, ProductCallback callback) {
        // Executa a chamada de rede em uma Thread em background
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                // URL da API v0 do Open Food Facts
                URL url = new URL("https://world.openfoodfacts.org/api/v0/product/" + barcode + ".json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000); // Timeout de 5 segundos
                conn.setReadTimeout(5000);

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                JSONObject json = new JSONObject(result.toString());
                
                // Status 1 significa produto encontrado
                if (json.has("status") && json.getInt("status") == 1) {
                    JSONObject product = json.getJSONObject("product");

                    // Tenta puxar em português primeiro, se não achar puxa o genérico
                    String nome = product.optString("product_name_pt", product.optString("product_name", ""));
                    String marca = product.optString("brands", "");
                    String ingredientes = product.optString("ingredients_text_pt", product.optString("ingredients_text", ""));
                    String embalagem = product.optString("packaging", "");

                    // Retorna os dados preenchidos para a Thread Principal da Tela (UI Thread)
                    handler.post(() -> callback.onSuccess(nome, marca, ingredientes, embalagem));
                } else {
                    handler.post(() -> callback.onError("Produto não encontrado na base mundial."));
                }
            } catch (Exception e) {
                handler.post(() -> callback.onError("Erro na conexão (Sem internet ou API fora)."));
            }
        });
    }
}
