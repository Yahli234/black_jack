package com.example.black_jack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity {

    private final FirebaseRepo repo = new FirebaseRepo();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (repo.currentUid() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main_menu);

        TextView tv = findViewById(R.id.welcomeTxt);
        tv.setText("Welcome " + repo.currentEmail());

        findViewById(R.id.playBtn).setOnClickListener(v ->
                startActivity(new Intent(this, GameActivity.class)));

        findViewById(R.id.logoutBtn).setOnClickListener(v -> {
            repo.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
