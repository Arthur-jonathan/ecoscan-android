package br.fatecgru.ecoscan;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

/**
 * Tela de Cadastro substituída pelo Dialog Inteligente (Motor de Regras) 
 * que aparece diretamente na MainActivity.
 * Mantida apenas como Stub estrutural para não quebrar referências antigas.
 */
public class CadastroActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Como migramos para o AlertDialog inteligente na MainActivity,
        // esta Activity antiga não é mais necessária.
        finish();
    }
}
