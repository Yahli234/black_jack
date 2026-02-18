package com.example.black_jack;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ישר ל-LoginActivity ואז סוגר את MainActivity
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
