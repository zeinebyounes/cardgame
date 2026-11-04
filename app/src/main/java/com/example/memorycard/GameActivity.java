package com.example.memorycard;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.memorycard.data.CardData;
import com.example.memorycard.data.ScoreDao;

import java.util.List;
import java.util.Locale;

public class GameActivity extends AppCompatActivity {
    public static final String EXTRA_LEVEL = "level";
    private static final long FLIP_BACK_DELAY_MS = 800;

    private long userId;
    private String username;
    private int level;

    private GridLayout grid;
    private TextView tvMoves, tvTime;
    private List<String> cards;
    private Button[] buttons;
    private boolean[] matched;

    private int firstIndex = -1;
    private boolean busy = false;
    private int moves = 0;
    private int seconds = 0;
    private int pairsFound = 0;
    private boolean timerStarted = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            seconds++;
            tvTime.setText(formatTime(seconds));
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        userId = getIntent().getLongExtra(MenuActivity.EXTRA_USER_ID, -1);
        username = getIntent().getStringExtra(MenuActivity.EXTRA_USERNAME);
        level = getIntent().getIntExtra(EXTRA_LEVEL, CardData.LEVEL_EASY);

        grid = findViewById(R.id.grid);
        tvMoves = findViewById(R.id.tvMoves);
        tvTime = findViewById(R.id.tvTime);
        ((TextView) findViewById(R.id.tvLevel)).setText(CardData.getLevelName(level));
        findViewById(R.id.btnRestart).setOnClickListener(v -> startNewGame());

        startNewGame();
    }

    private void startNewGame() {
        handler.removeCallbacksAndMessages(null);
        firstIndex = -1;
        busy = false;
        moves = 0;
        seconds = 0;
        pairsFound = 0;
        timerStarted = false;
        tvMoves.setText("Coups : 0");
        tvTime.setText(formatTime(0));
        buildBoard();
    }

    private void buildBoard() {
        grid.removeAllViews();
        cards = CardData.getShuffledCards(level);
        int cols = CardData.getColumns(level);
        int n = cards.size();
        grid.setColumnCount(cols);
        grid.setRowCount((n + cols - 1) / cols);
        buttons = new Button[n];
        matched = new boolean[n];

        for (int i = 0; i < n; i++) {
            Button b = new Button(this);
            b.setText("?");
            b.setTextSize(28);
            b.setAllCaps(false);
            b.setPadding(0, 0, 0, 0);
            GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED),
                    GridLayout.spec(GridLayout.UNDEFINED, 1f));
            lp.width = 0;
            lp.height = dp(76);
            lp.setMargins(dp(4), dp(4), dp(4), dp(4));
            b.setLayoutParams(lp);
            final int idx = i;
            b.setOnClickListener(v -> onCardClick(idx));
            buttons[i] = b;
            grid.addView(b);
        }
    }

    private void onCardClick(int i) {
        if (busy || matched[i] || i == firstIndex) return;

        if (!timerStarted) {
            timerStarted = true;
            handler.postDelayed(tick, 1000);
        }

        buttons[i].setText(cards.get(i));

        if (firstIndex == -1) {
            firstIndex = i;
            return;
        }

        moves++;
        tvMoves.setText("Coups : " + moves);
        final int a = firstIndex;
        final int b = i;
        firstIndex = -1;

        if (cards.get(a).equals(cards.get(b))) {
            matched[a] = true;
            matched[b] = true;
            buttons[a].setAlpha(0.5f);
            buttons[b].setAlpha(0.5f);
            pairsFound++;
            if (pairsFound == CardData.getPairs(level)) onWin();
        } else {
            busy = true;
            handler.postDelayed(() -> {
                buttons[a].setText("?");
                buttons[b].setText("?");
                busy = false;
            }, FLIP_BACK_DELAY_MS);
        }
    }

    private void onWin() {
        handler.removeCallbacks(tick);
        new ScoreDao(this).saveScore(userId, level, moves, seconds);

        new AlertDialog.Builder(this)
                .setTitle("🎉 Bravo !")
                .setMessage("Tu as terminé en " + moves + " coups et " + formatTime(seconds) + ".")
                .setCancelable(false)
                .setPositiveButton("Rejouer", (d, w) -> startNewGame())
                .setNeutralButton("Classement", (d, w) -> {
                    Intent i = new Intent(this, LeaderboardActivity.class);
                    i.putExtra(MenuActivity.EXTRA_USER_ID, userId);
                    i.putExtra(LeaderboardActivity.EXTRA_MODE, LeaderboardActivity.MODE_TOP);
                    startActivity(i);
                    finish();
                })
                .setNegativeButton("Menu", (d, w) -> finish())
                .show();
    }

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                getResources().getDisplayMetrics());
    }

    static String formatTime(int s) {
        return String.format(Locale.US, "%02d:%02d", s / 60, s % 60);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
