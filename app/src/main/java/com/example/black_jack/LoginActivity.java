package com.example.black_jack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPass;
    private final FirebaseRepo repo = new FirebaseRepo();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // אם כבר מחובר -> ישר לתפריט
        if (repo.currentUid() != null) {
            startActivity(new Intent(this, MainMenuActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.username);   // אפשר לשנות id ל-email
        etPass  = findViewById(R.id.password);

        findViewById(R.id.loginBtn).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();

            if (email.isEmpty()) { etEmail.setError("Required"); return; }
            if (pass.isEmpty()) { etPass.setError("Required"); return; }

            repo.login(email, pass)
                    .addOnSuccessListener(r -> {
                        startActivity(new Intent(this, MainMenuActivity.class));
                        finish();
                    })
                    .addOnFailureListener(err ->
                            Toast.makeText(this, err.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        findViewById(R.id.goRegisterBtn).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class))
        );
    }
}
