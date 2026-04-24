package com.example.flashcardexam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

public class ProfileActivity extends AppCompatActivity {
    private TextView tvEmail, tvTestsPassed;
    private Button btnLogout;
    private AuthViewModel authViewModel;
    private ProfileViewModel profileViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        profileViewModel = new ViewModelProvider(this).get(ProfileViewModel.class);

        tvEmail = findViewById(R.id.tvEmail);
        tvTestsPassed = findViewById(R.id.tvTestsPassed);
        btnLogout = findViewById(R.id.btnLogout);

        if (authViewModel.getUser().getValue() != null) {
            tvEmail.setText(authViewModel.getUser().getValue().getEmail());
        }

        profileViewModel.getTestsPassed().observe(this, count -> {
            tvTestsPassed.setText("Тестов пройдено: " + count);
        });

        btnLogout.setOnClickListener(v -> {
            authViewModel.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}