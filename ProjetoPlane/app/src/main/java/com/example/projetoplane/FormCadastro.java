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

public class FormCadastro extends AppCompatActivity {

    private static final String TAG = "CADASTRO_DEBUG";

    private EditText editNome, editCpf, editDataNascimento, editEmail, editSenha;
    private Button btnCadastrar;
    private TextView textTelaLogin;
    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form_cadastro);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Inicializa o Realm
        Realm.init(this);
        realm = Realm.getDefaultInstance();

        // Vincula os componentes do layout
        editNome = findViewById(R.id.edit_nome);
        editCpf = findViewById(R.id.edit_cpf);
        editDataNascimento = findViewById(R.id.edit_data_nascimento);
        editEmail = findViewById(R.id.edit_email);
        editSenha = findViewById(R.id.edit_senha);
        btnCadastrar = findViewById(R.id.btn_cadastrar);
        textTelaLogin = findViewById(R.id.text_tela_login);

        btnCadastrar.setOnClickListener(v -> salvarUsuario());

        textTelaLogin.setOnClickListener(v -> {
            Intent intent = new Intent(FormCadastro.this, FormLogin.class);
            startActivity(intent);
        });
    }

    private void salvarUsuario() {
        String nome = editNome.getText().toString().trim();
        String cpf = editCpf.getText().toString().trim();
        String dataNascimento = editDataNascimento.getText().toString().trim();
        String email = editEmail.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();

        // Validação básica
        if (nome.isEmpty() || cpf.isEmpty() || dataNascimento.isEmpty() || email.isEmpty() || senha.isEmpty())
        {
            Toast.makeText(this, "Preencha todos os campos!", Toast.LENGTH_SHORT).show();
            Log.w(TAG, "Tentativa de cadastro com campos vazios.");
            return;
        }

        Log.d(TAG, "Iniciando transação de cadastro para CPF: " + cpf);

        realm.executeTransactionAsync(r -> {
                    Usuario existente = r.where(Usuario.class).equalTo("cpf", cpf).findFirst();

                    if (existente != null) {
                        Log.w(TAG, "Usuário com CPF " + cpf + " já existe!");
                        runOnUiThread(() ->
                                Toast.makeText(FormCadastro.this, "Usuário com este CPF já existe!", Toast.LENGTH_SHORT).show()
                        );
                        return;
                    }

                    // Calcula o próximo ID
                    Number currentId = r.where(Usuario.class).max("id");
                    long nextId = (currentId == null) ? 1 : currentId.longValue() + 1;

                    // Cria e salva o novo usuário
                    Usuario usuario = r.createObject(Usuario.class, nextId);
                    usuario.setNome(nome);
                    usuario.setCpf(cpf);
                    usuario.setDataNascimento(dataNascimento);
                    usuario.setEmail(email);
                    usuario.setSenha(senha);

                    Log.i(TAG, "Usuário salvo com sucesso: " + usuario.getNome() + " | CPF: " + usuario.getCpf());
                    Log.d(TAG, "Dados completos: " +
                            "ID=" + usuario.getId() + ", " +
                            "Nome=" + usuario.getNome() + ", " +
                            "Email=" + usuario.getEmail());

                    runOnUiThread(() -> {
                        Toast.makeText(FormCadastro.this, "Usuário cadastrado com sucesso!", Toast.LENGTH_SHORT).show();
                        limparCampos();
                    });

                }, () -> Log.d(TAG, "Transação finalizada com sucesso."),
                error -> Log.e(TAG, "Erro ao salvar usuário: " + error.getMessage()));
    }

    private void limparCampos()
    {
        editNome.setText("");
        editCpf.setText("");
        editDataNascimento.setText("");
        editEmail.setText("");
        editSenha.setText("");
        Log.d(TAG, "Campos limpos após cadastro.");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        realm.close();
        Log.d(TAG, "Realm fechado e FormCadastro destruído.");
    }
}
