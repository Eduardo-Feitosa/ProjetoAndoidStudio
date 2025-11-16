package com.example.projetoplane;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetoplane.entities.Relatorio;

import io.realm.Realm;

public class EditarRelatorioActivity extends AppCompatActivity {

    private EditText editNome, editObservacoes, editLucro, editEnvolvidos;
    private Button btnSalvarAlteracoes, btnVoltar;
    private Realm realm;
    private long relatorioId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alterar_relatorio);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Inicializa Realm
        Realm.init(this);
        realm = Realm.getDefaultInstance();

        // Mapeia os elementos do layout
        editNome = findViewById(R.id.edit_nome_oportunidade_editar);
        editObservacoes = findViewById(R.id.edit_observacoes_editar);
        editLucro = findViewById(R.id.edit_lucro_editar);
        editEnvolvidos = findViewById(R.id.edit_envolvidos_editar);
        btnSalvarAlteracoes = findViewById(R.id.btn_salvar_alteracoes);
        btnVoltar = findViewById(R.id.btn_voltar_editar);

        // Recupera o ID do relatório vindo da Intent
        relatorioId = getIntent().getLongExtra("relatorio_id", -1);

        if (relatorioId != -1) {
            carregarRelatorio(relatorioId);
        } else {
            Toast.makeText(this, "Erro: relatório não encontrado", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Botão para voltar
        btnVoltar.setOnClickListener(v -> {
            Intent intent = new Intent(this, ActivityListaRelatorios.class);
            startActivity(intent);
            finish();
        });

        // Botão para salvar alterações
        btnSalvarAlteracoes.setOnClickListener(v -> salvarAlteracoes());
    }

    private void carregarRelatorio(long id) {
        Relatorio relatorio = realm.where(Relatorio.class).equalTo("id", id).findFirst();
        if (relatorio != null) {
            editNome.setText(relatorio.getNomeOportunidade());
            editObservacoes.setText(relatorio.getObservacoes());
            editLucro.setText(String.valueOf(relatorio.getLucro()));
            editEnvolvidos.setText(relatorio.getEnvolvidos());
        }
    }

    private void salvarAlteracoes() {
        // Pega os valores dos campos
        String nome = editNome.getText().toString().trim();
        String observacoes = editObservacoes.getText().toString().trim();
        String lucroStr = editLucro.getText().toString().trim();
        double lucro = lucroStr.isEmpty() ? 0 : Double.parseDouble(lucroStr);
        String envolvidos = editEnvolvidos.getText().toString().trim();

        // Salva em background para evitar crash no UI thread
        new Thread(() -> {
            Realm realmInstance = Realm.getDefaultInstance();
            realmInstance.executeTransaction(r -> {
                Relatorio relatorio = r.where(Relatorio.class).equalTo("id", relatorioId).findFirst();
                if (relatorio != null) {
                    relatorio.setNomeOportunidade(nome);
                    relatorio.setObservacoes(observacoes);
                    relatorio.setLucro(lucro);
                    relatorio.setEnvolvidos(envolvidos);
                }
            });
            realmInstance.close();

            runOnUiThread(() -> {
                Toast.makeText(this, "Relatório atualizado com sucesso!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, ActivityListaRelatorios.class));
                finish();
            });
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
    }
}
