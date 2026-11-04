package com.example.memorycard;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.memorycard.data.UserDao;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etConfirm = findViewById(R.id.etConfirm);
        UserDao userDao = new UserDao(this);

        findViewById(R.id.btnRegister).setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (username.length() < 3) {
                etUsername.setError("Min 3 caractères");
                return;
            }
            if (password.length() < 6) {
                etPassword.setError("Min 6 caractères");
                return;
            }
            if (!password.equals(confirm)) {
                etConfirm.setError("Les mots de passe sont différents");
                return;
            }
            long id = userDao.register(username, password);
            if (id == -1) {
                etUsername.setError("Nom d'utilisateur déjà pris");
                return;
            }
            Toast.makeText(this, "Compte créé, connecte-toi", Toast.LENGTH_SHORT).show();
            finish();
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}
