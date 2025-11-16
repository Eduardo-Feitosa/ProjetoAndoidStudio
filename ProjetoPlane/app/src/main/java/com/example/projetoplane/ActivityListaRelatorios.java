package com.example.projetoplane;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetoplane.adapters.RelatorioAdapter;
import com.example.projetoplane.entities.Relatorio;

import java.util.ArrayList;
import java.util.List;

import io.realm.Realm;
import io.realm.RealmResults;

public class ActivityListaRelatorios extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Button btnVoltar;
    private Realm realm;
    private RelatorioAdapter adapter;
    private List<Relatorio> listaDeRelatorios = new ArrayList<>();

    private static final String TAG = "LISTA_RELATORIOS_DEBUG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lista_relatorios);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        recyclerView = findViewById(R.id.recyclerRelatorios);
        btnVoltar = findViewById(R.id.btn_voltar);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        Realm.init(this);
        realm = Realm.getDefaultInstance();

        carregarRelatorios();

        btnVoltar.setOnClickListener(v -> {
            Intent intent = new Intent(ActivityListaRelatorios.this, FormRelatorio.class);
            startActivity(intent);
            finish();
        });


    }

    private void carregarRelatorios() {
        RealmResults<Relatorio> resultados = realm.where(Relatorio.class).findAll();

        listaDeRelatorios.clear();
        listaDeRelatorios.addAll(realm.copyFromRealm(resultados));

        adapter = new RelatorioAdapter(this, listaDeRelatorios, new RelatorioAdapter.OnItemActionListener() {
            @Override
            public void onEditarClick(Relatorio relatorio) {
                long id = relatorio.getId();
                Intent intent = new Intent(ActivityListaRelatorios.this, EditarRelatorioActivity.class);
                intent.putExtra("relatorio_id", id);
                startActivity(intent);
            }

            @Override
            public void onDeletarClick(Relatorio relatorio) {
                long id = relatorio.getId();
                new AlertDialog.Builder(ActivityListaRelatorios.this)
                        .setTitle("Excluir relatório")
                        .setMessage("Tem certeza que deseja excluir este relatório?")
                        .setPositiveButton("Sim", (dialog, which) -> deletarRelatorio(id))
                        .setNegativeButton("Cancelar", null)
                        .show();
            }
        });

        recyclerView.setAdapter(adapter);
        Log.d(TAG, "Relatórios carregados: " + listaDeRelatorios.size());


    }

    private void deletarRelatorio(long id) {
        new Thread(() -> {
            Realm realmInstance = Realm.getDefaultInstance();
            realmInstance.executeTransaction(r -> {
                Relatorio relatorio = r.where(Relatorio.class).equalTo("id", id).findFirst();
                if (relatorio != null)
                {
                    relatorio.deleteFromRealm();
                }
            });
            realmInstance.close();

            runOnUiThread(this::carregarRelatorios); // Atualiza a lista no UI thread
        }).start();
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
    }
}
