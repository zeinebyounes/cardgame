package com.example.memorycard;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.memorycard.data.CardData;

public class MenuActivity extends AppCompatActivity {
    public static final String EXTRA_USER_ID = "user_id";
    public static final String EXTRA_USERNAME = "username";

    private long userId;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        userId = getIntent().getLongExtra(EXTRA_USER_ID, -1);
        username = getIntent().getStringExtra(EXTRA_USERNAME);
        ((TextView) findViewById(R.id.tvWelcome)).setText("Bienvenue " + username + " 👋");

        findViewById(R.id.btnEasy).setOnClickListener(v -> startGame(CardData.LEVEL_EASY));
        findViewById(R.id.btnMedium).setOnClickListener(v -> startGame(CardData.LEVEL_MEDIUM));
        findViewById(R.id.btnHard).setOnClickListener(v -> startGame(CardData.LEVEL_HARD));

        findViewById(R.id.btnLeaderboard).setOnClickListener(v -> openScores(LeaderboardActivity.MODE_TOP));
        findViewById(R.id.btnHistory).setOnClickListener(v -> openScores(LeaderboardActivity.MODE_HISTORY));

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void startGame(int level) {
        Intent i = new Intent(this, GameActivity.class);
        i.putExtra(EXTRA_USER_ID, userId);
        i.putExtra(EXTRA_USERNAME, username);
        i.putExtra(GameActivity.EXTRA_LEVEL, level);
        startActivity(i);
    }

    private void openScores(String mode) {
        Intent i = new Intent(this, LeaderboardActivity.class);
        i.putExtra(EXTRA_USER_ID, userId);
        i.putExtra(LeaderboardActivity.EXTRA_MODE, mode);
        startActivity(i);
    }
}
