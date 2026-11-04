package com.example.memorycard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.memorycard.data.UserDao;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etUsername = findViewById(R.id.etUsername);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoRegister = findViewById(R.id.btnGoRegister);
        UserDao userDao = new UserDao(this);

        btnLogin.setOnClickListener(v -> {
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString();
            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Remplis tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }
            long uid = userDao.login(username, password);
            if (uid == -1) {
                Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, MenuActivity.class);
            i.putExtra(MenuActivity.EXTRA_USER_ID, uid);
            i.putExtra(MenuActivity.EXTRA_USERNAME, username);
            startActivity(i);
            finish();
        });

        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }
}
