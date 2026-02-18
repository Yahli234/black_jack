package com.example.black_jack;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPass;
    private final FirebaseRepo repo = new FirebaseRepo();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etEmail = findViewById(R.id.regUsername);
        etPass  = findViewById(R.id.regPassword);

        findViewById(R.id.registerBtn).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass  = etPass.getText().toString();

            if (email.isEmpty()) { etEmail.setError("Required"); return; }
            if (!email.contains("@")) { etEmail.setError("Email format"); return; }
            if (pass.length() < 6) { etPass.setError("Min 6 chars"); return; }

            repo.register(email, pass)
                    .addOnSuccessListener(r -> {
                        Toast.makeText(this, "Registered!", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(err ->
                            Toast.makeText(this, err.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        findViewById(R.id.backToLoginBtn).setOnClickListener(v -> finish());
    }
}
