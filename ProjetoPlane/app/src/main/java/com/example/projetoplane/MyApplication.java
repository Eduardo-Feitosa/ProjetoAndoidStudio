package com.example.projetoplane;

import android.app.Application;

import com.example.projetoplane.entities.MyRealmModule;

import io.realm.Realm;
import io.realm.RealmConfiguration;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Inicializa o Realm uma única vez
        Realm.init(this);

        // Cria a configuração padrão com o módulo registrado
        RealmConfiguration config = new RealmConfiguration.Builder()
                .name("plane.realm")
                .schemaVersion(1)
                .modules(new MyRealmModule()) // 🔹 Adiciona o módulo que contém Usuario
                .deleteRealmIfMigrationNeeded()
                .build();

        // Define essa configuração como padrão
        Realm.setDefaultConfiguration(config);
    }
}
