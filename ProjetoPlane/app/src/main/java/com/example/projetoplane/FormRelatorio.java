package com.example.projetoplane;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetoplane.entities.Relatorio;

import java.util.ArrayList;

import io.realm.Realm;
import io.realm.RealmResults;

public class FormRelatorio extends AppCompatActivity {

    private static final String TAG = "RELATORIO_DEBUG";

    private EditText editNomeOportunidade, editObservacoes, editLucro, editEnvolvidos;
    private Button btnSalvar, btnListaRelatorios,  btnSair;

    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_relatorio);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Inicializa Realm
        Realm.init(this);
        realm = Realm.getDefaultInstance();

        // Vincula componentes do layout
        editNomeOportunidade = findViewById(R.id.edit_nome_oportunidade);
        editObservacoes = findViewById(R.id.edit_observacoes);
        editLucro = findViewById(R.id.edit_lucro);
        editEnvolvidos = findViewById(R.id.edit_envolvidos);
        btnSalvar = findViewById(R.id.btn_salvar);
        btnListaRelatorios = findViewById(R.id.btn_lista_relatorios);
        btnSair = findViewById(R.id.btn_sair);


        // Botão salvar relatório
        btnSalvar.setOnClickListener(v -> salvarRelatorio());

        // Botão lista de relatórios (apenas log por enquanto)
        btnListaRelatorios.setOnClickListener(v -> {
            Intent intent = new Intent(FormRelatorio.this, ActivityListaRelatorios.class);
            startActivity(intent);
        });


        btnSair.setOnClickListener(v -> realizarLogout());

        carregarRelatorios();
    }

    private void carregarRelatorios() {
        RealmResults<Relatorio> relatorios = realm.where(Relatorio.class).findAll();

        ArrayList<String> lista = new ArrayList<>();

        for (Relatorio r : relatorios) {
            lista.add(r.getNomeOportunidade() + " - Lucro: " + r.getLucro());
        }

        if (lista.isEmpty()) {
            lista.add("Nenhum relatório cadastrado");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, lista);

        Log.d(TAG, "Relatórios carregados: " + lista.size());
    }

    private void salvarRelatorio() {
        String nome = editNomeOportunidade.getText().toString().trim();
        String obs = editObservacoes.getText().toString().trim();
        String lucroStr = editLucro.getText().toString().trim();
        String envolvidos = editEnvolvidos.getText().toString().trim();

        // Validação básica
        if (nome.isEmpty() || lucroStr.isEmpty())
        {
            Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show();
            Log.w(TAG, "Tentativa de salvar relatório com campos obrigatórios vazios.");
            return;
        }

        double lucro;
        try {
            lucro = Double.parseDouble(lucroStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Digite um valor válido para lucro.", Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "Iniciando transação para salvar relatório: " + nome);

        realm.executeTransactionAsync(r -> {
            // Calcula próximo ID
            Number currentId = r.where(Relatorio.class).max("id");
            long nextId = (currentId == null) ? 1 : currentId.longValue() + 1;

            // Cria objeto Relatorio
            Relatorio relatorio = r.createObject(Relatorio.class, nextId);
            relatorio.setNomeOportunidade(nome);
            relatorio.setObservacoes(obs);
            relatorio.setLucro(lucro);
            relatorio.setEnvolvidos(envolvidos);

            Log.i(TAG, "Relatório salvo com sucesso: " + nome);

        }, () -> {
            Toast.makeText(FormRelatorio.this, "Relatório cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
            limparCampos();
            Log.d(TAG, "Transação finalizada com sucesso.");
        }, error -> Log.e(TAG, "Erro ao salvar relatório: " + error.getMessage()));
    }



    private void listarRelatorios() {
        // Apenas log para testar
        realm.executeTransaction(r -> {
            for (Relatorio relatorio : r.where(Relatorio.class).findAll()) {
                Log.d(TAG, "Relatório: " + relatorio.getNomeOportunidade() + " | Lucro: " + relatorio.getLucro());
            }
        });
        Toast.makeText(this, "Confira os logs para ver os relatórios salvos.", Toast.LENGTH_SHORT).show();
    }

    private void limparCampos() {
        editNomeOportunidade.setText("");
        editObservacoes.setText("");
        editLucro.setText("");
        editEnvolvidos.setText("");
        Log.d(TAG, "Campos limpos após salvar relatório.");
    }

    private void realizarLogout() {
        Log.d(TAG, "Usuário clicou em sair. Limpando cache de login...");

        // 🔹 Apaga dados do login armazenados
        SharedPreferences prefs = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        prefs.edit().clear().apply();

        // 🔹 Redireciona para a tela de login e limpa o histórico
        Intent intent = new Intent(FormRelatorio.this, FormLogin.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();

        Toast.makeText(this, "Logout realizado com sucesso!", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
        Log.d(TAG, "Realm fechado e FormRelatorio destruído.");
    }
}
