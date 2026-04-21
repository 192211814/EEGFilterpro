package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.ApiService;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText emailEditText;
    private EditText passwordEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        emailEditText = findViewById(R.id.editTextTextEmailAddress);
        passwordEditText = findViewById(R.id.editTextTextPassword);

        Button signInButton = findViewById(R.id.button2);
        signInButton.setOnClickListener(v -> loginUser());

        TextView signUpTextView = findViewById(R.id.textView10);
        signUpTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistrationActivity.class);
            startActivity(intent);
        });

        TextView forgotPasswordTextView = findViewById(R.id.textView9);
        forgotPasswordTextView.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ResetPasswordActivity.class);
            startActivity(intent);
        });
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        ApiModels.LoginRequest request = new ApiModels.LoginRequest(email, password);

        apiService.login(request).enqueue(new Callback<ApiModels.LoginResponse>() {
            @Override
            public void onResponse(Call<ApiModels.LoginResponse> call, Response<ApiModels.LoginResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiModels.LoginResponse authResponse = response.body();
                    if ("success".equals(authResponse.status)) {
                        // Clear old session data
                        getSharedPreferences("ProfilePrefs", MODE_PRIVATE).edit().clear().apply();
                        getSharedPreferences("AuthPrefs", MODE_PRIVATE).edit().clear().apply();
                        com.simats.eegfilterpro.utils.StorageUtils.clearSavedFiles(LoginActivity.this);

                        // Save new token
                        if (authResponse.token != null) {
                            getSharedPreferences("AuthPrefs", MODE_PRIVATE).edit()
                                    .putString("token", authResponse.token)
                                    .apply();
                        }

                        // Save basic user info temporarily
                        if (authResponse.user != null) {
                            getSharedPreferences("ProfilePrefs", MODE_PRIVATE).edit()
                                    .putString("firstName", authResponse.user.name != null ? authResponse.user.name : "")
                                    .putString("email", authResponse.user.email != null ? authResponse.user.email : email)
                                    .apply();
                        }

                        Toast.makeText(LoginActivity.this, "Welcome back!", Toast.LENGTH_SHORT).show();

                        // Navigate to Dashboard
                        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(LoginActivity.this, "Login failed: " + authResponse.message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e("LoginActivity", "Login failed: " + errorBody);
                        Toast.makeText(LoginActivity.this, "Login failed: " + errorBody, Toast.LENGTH_LONG).show();
                    } catch (IOException e) {
                        Log.e("LoginActivity", "Error reading error body", e);
                        Toast.makeText(LoginActivity.this, "Login failed. Check credentials.", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiModels.LoginResponse> call, Throwable t) {
                Log.e("LoginActivity", "Network error", t);
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
