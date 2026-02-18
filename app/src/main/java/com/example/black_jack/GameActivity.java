package com.example.black_jack;

import android.widget.ImageView;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;

public class GameActivity extends AppCompatActivity {

    TextView tvStatus;
    TextView tvTimer;
    TextView tvTotals;

    ImageView ivDealer1;
    ImageView ivDealer2;
    ImageView ivPlayer1;
    ImageView ivPlayer2;
    ImageView ivPlayer3;

    RecyclerView rv;
    private final GameEngine engine = new GameEngine();
    private final FirebaseRepo repo = new FirebaseRepo();

    private TextView tvDealer, tvPlayer;
    private CountDownTimer timer;

    private final ArrayList<ScoreItem> history = new ArrayList<>();
    private ScoreAdapter adapter;

    private static final long TURN_MS = 20000; // 20s לתור

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        if (repo.currentUid() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        tvStatus = findViewById(R.id.tvStatus);
        tvTimer  = findViewById(R.id.tvTimer);
        tvTotals = findViewById(R.id.tvTotals);

        ivDealer1 = findViewById(R.id.ivDealer1);
        ivDealer2 = findViewById(R.id.ivDealer2);
        ivPlayer1 = findViewById(R.id.ivPlayer1);
        ivPlayer2 = findViewById(R.id.ivPlayer2);
        ivPlayer3 = findViewById(R.id.ivPlayer3);

        RecyclerView rv = findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ScoreAdapter(history);
        rv.setAdapter(adapter);

        findViewById(R.id.btnNewGame).setOnClickListener(v -> startNewGame());
        findViewById(R.id.btnHit).setOnClickListener(v -> {
            engine.hit();
            render(false);
            if (engine.getState().gameOver) onGameOver();
        });
        findViewById(R.id.btnStand).setOnClickListener(v -> {
            engine.stand();
            render(true);
            onGameOver();
        });

        findViewById(R.id.btnBackMenu).setOnClickListener(v -> {
            cancelTimer();
            startActivity(new Intent(this, MainMenuActivity.class));
            finish();
        });

        listenScores();
        startNewGame();
    }

    private void startNewGame() {
        engine.newGame();
        render(false);
        restartTurnTimer();
        if (engine.getState().gameOver) onGameOver();
    }

    private int cardResId(Card c) {
        String r;
        if (c.rank == 1) r = "a";
        else if (c.rank == 11) r = "j";
        else if (c.rank == 12) r = "q";
        else if (c.rank == 13) r = "k";
        else r = String.valueOf(c.rank);

        String s;
        switch (c.suit) {
            case SPADES: s = "s"; break;
            case HEARTS: s = "h"; break;
            case DIAMONDS: s = "d"; break;
            default: s = "c"; break;
        }

        String name = "card_" + r + s;  // למשל card_as
        return getResources().getIdentifier(name, "drawable", getPackageName());
    }

    private void onGameOver() {
        cancelTimer();
        render(true);

        GameEngine.Result r = engine.getResult();
        String result = (r == GameEngine.Result.WIN) ? "WIN" :
                (r == GameEngine.Result.DRAW) ? "DRAW" : "LOSE";

        repo.addScore(
                repo.currentUid(),
                result,
                engine.getState().playerTotal,
                engine.getState().dealerTotal
        );

        new AlertDialog.Builder(this)
                .setTitle("Game Over")
                .setMessage(engine.getState().message)
                .setPositiveButton("New Game", (d, w) -> startNewGame())
                .setNegativeButton("Close", null)
                .show();
    }

    private void render(boolean revealDealer) {
        GameState s = engine.getState();
        tvStatus.setText(s.message);

        tvPlayer.setText("Player: " + cardsText(s.player) + " = " + s.playerTotal);

        if (revealDealer) {
            tvDealer.setText("Dealer: " + cardsText(s.dealer) + " = " + s.dealerTotal);
        } else {
            // hide second dealer card
            if (s.dealer.size() >= 2) {
                tvDealer.setText("Dealer: " + s.dealer.get(0).shortName() + ", ?");
            } else {
                tvDealer.setText("Dealer: ?");
            }
        }
    }

    private String cardsText(ArrayList<Card> cards) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(cards.get(i).shortName());
        }
        return sb.toString();
    }

    private void restartTurnTimer() {
        cancelTimer();
        timer = new CountDownTimer(TURN_MS, 1000) {
            @Override public void onTick(long ms) {
                tvTimer.setText("Time: " + (ms / 1000) + "s");
            }
            @Override public void onFinish() {
                tvTimer.setText("Time: 0s");
                // אם נגמר הזמן -> Stand אוטומטי
                engine.stand();
                render(true);
                onGameOver();
            }
        }.start();
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void listenScores() {
        repo.scoresQuery(repo.currentUid()).addSnapshotListener((snap, e) -> {
            if (e != null || snap == null) return;

            history.clear();
            for (DocumentSnapshot d : snap.getDocuments()) {
                String result = d.getString("result");
                Long p = d.getLong("playerTotal");
                Long de = d.getLong("dealerTotal");
                Long t = d.getLong("createdAt");
                if (result == null || p == null || de == null || t == null) continue;
                history.add(new ScoreItem(result, p.intValue(), de.intValue(), t));
            }
            adapter.notifyDataSetChanged();
        });
    }
}
