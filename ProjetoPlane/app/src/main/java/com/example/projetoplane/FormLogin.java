package com.example.projetoplane;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetoplane.entities.Usuario;

import io.realm.Realm;

import android.content.Intent;
import android.content.SharedPreferences;


public class FormLogin extends AppCompatActivity {

    private static final String TAG = "LOGIN_DEBUG";

    private EditText editEmail, editSenha;
    private Button btnLogin;
    private TextView textTelaCadastro;
    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_login);

        SharedPreferences prefs = getSharedPreferences("loginPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (isLoggedIn) {
            // Vai direto para o relatório
            Intent intent = new Intent(FormLogin.this, FormRelatorio.class);
            startActivity(intent);
            finish();
            return;
        }


        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Inicializa Realm
        Realm.init(this);
        realm = Realm.getDefaultInstance();

        // Vincula componentes do layout
        editEmail = findViewById(R.id.edit_email);
        editSenha = findViewById(R.id.edit_senha);
        btnLogin = findViewById(R.id.btn_login);
        textTelaCadastro = findViewById(R.id.text_tela_cad);

        // Botão login
        btnLogin.setOnClickListener(v -> realizarLogin());

        // Vai para cadastro
        textTelaCadastro.setOnClickListener(v -> {
            Intent intent = new Intent(FormLogin.this, FormCadastro.class);
            startActivity(intent);
        });
    }

    private void realizarLogin() {
        String email = editEmail.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();

        if (email.isEmpty() || senha.isEmpty()) {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Busca usuário no Realm
        Usuario usuario = realm.where(Usuario.class)
                .equalTo("email", email)
                .equalTo("senha", senha)
                .findFirst();

        if (usuario != null) {
            Log.d(TAG, "Login realizado com sucesso: " + usuario.getNome());
            Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();

            getSharedPreferences("loginPrefs", MODE_PRIVATE)
                    .edit()
                    .putBoolean("isLoggedIn", true)
                    .putString("emailUsuario", email)
                    .apply();

            // Redireciona para FormRelatorio
            Intent intent = new Intent(FormLogin.this, FormRelatorio.class);

            // Se futuramente quiser passar o usuário logado:
            // intent.putExtra("usuarioLogado", usuario);

            startActivity(intent);
            finish(); // fecha a tela de login
        } else {
            Log.w(TAG, "Email ou senha inválidos");
            Toast.makeText(this, "Email ou senha inválidos", Toast.LENGTH_SHORT).show();
        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) {
            realm.close();
        }
    }

}
