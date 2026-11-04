package com.example.memorycard;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.memorycard.data.CardData;
import com.example.memorycard.data.Score;
import com.example.memorycard.data.ScoreDao;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LeaderboardActivity extends AppCompatActivity {
    public static final String EXTRA_MODE = "mode";
    public static final String MODE_TOP = "top";
    public static final String MODE_HISTORY = "history";

    private ScoreDao scoreDao;
    private ListView list;
    private TextView tvTitle, tvEmpty;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        scoreDao = new ScoreDao(this);
        userId = getIntent().getLongExtra(MenuActivity.EXTRA_USER_ID, -1);
        String mode = getIntent().getStringExtra(EXTRA_MODE);

        list = findViewById(R.id.listScores);
        tvTitle = findViewById(R.id.tvTitle);
        tvEmpty = findViewById(R.id.tvEmpty);
        View levelBar = findViewById(R.id.levelBar);

        if (MODE_HISTORY.equals(mode)) {
            tvTitle.setText("📜 Mon historique");
            levelBar.setVisibility(View.GONE);
            showHistory();
        } else {
            findViewById(R.id.btnL1).setOnClickListener(v -> showTop(CardData.LEVEL_EASY));
            findViewById(R.id.btnL2).setOnClickListener(v -> showTop(CardData.LEVEL_MEDIUM));
            findViewById(R.id.btnL3).setOnClickListener(v -> showTop(CardData.LEVEL_HARD));
            showTop(CardData.LEVEL_EASY);
        }
    }

    private void showTop(int level) {
        tvTitle.setText("🏆 Top 10 - " + CardData.getLevelName(level));
        List<Score> scores = scoreDao.getTop10(level);
        List<String> rows = new ArrayList<>();
        int rank = 1;
        for (Score s : scores) {
            rows.add(rank++ + ". " + s.username + "  —  " + s.moves + " coups  —  "
                    + GameActivity.formatTime(s.seconds));
        }
        display(rows);
    }

    private void showHistory() {
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault());
        List<String> rows = new ArrayList<>();
        for (Score s : scoreDao.getHistory(userId)) {
            rows.add(fmt.format(new Date(s.playedAt)) + "  •  " + CardData.getLevelName(s.level)
                    + "  •  " + s.moves + " coups  •  " + GameActivity.formatTime(s.seconds));
        }
        display(rows);
    }

    private void display(List<String> rows) {
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
        list.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }
}
