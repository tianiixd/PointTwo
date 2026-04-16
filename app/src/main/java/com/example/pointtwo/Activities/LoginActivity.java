package com.example.pointtwo.Activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.pointtwo.SessionManager;
import com.example.pointtwo.Database.DatabaseHelper;
import com.example.pointtwo.Models.User;
import com.example.pointtwo.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;

    private MaterialButton btnLogin;

    private TextView tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        dbHelper = new DatabaseHelper(this);

        User currentUser = SessionManager.getInstance(this).getCurrentUser();

        if (currentUser != null) {
            goToDashboard(currentUser);
            return;
        }

        connectComponents();


        btnLogin.setOnClickListener(v -> validateLogin());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void validateLogin() {
        boolean isValid = true;
        String email = String.valueOf(etEmail.getText()).trim();
        String password = String.valueOf(etPassword.getText()).trim();

        tilEmail.setError(null);
        tilPassword.setError(null);

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email address");
            isValid = false;
        }

        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            isValid = false;
        } else if (password.length() < 2) {
            tilPassword.setError("Password must be at least 2 characters");
            isValid = false;
        }

        if (isValid) {
            User loggedInUser = dbHelper.authenticateAndGetUser(email, password);

            if (loggedInUser != null) {
                Toast.makeText(this, "Login Successfull!", Toast.LENGTH_LONG).show();
                SessionManager.getInstance(this).loginUser(loggedInUser);
                goToDashboard(loggedInUser);
            } else {
                Toast.makeText(this, "Invalid email or password", Toast.LENGTH_LONG).show();
            }
        }

    }

    private void goToDashboard(User user) {


        Intent intent;

        if ("Admin".equalsIgnoreCase(user.getRole())) {
            intent = new Intent(LoginActivity.this, TaskActivity.class);
        } else if ("Employee".equalsIgnoreCase(user.getRole())) {
            intent = new Intent(LoginActivity.this, TaskActivity.class);
        } else {
            intent = new Intent(LoginActivity.this, TaskActivity.class);
        }

        startActivity(intent);
        finish();
    }

    private void connectComponents() {

        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);

        tvGoToRegister = findViewById(R.id.tvGoToRegister);

    }
}