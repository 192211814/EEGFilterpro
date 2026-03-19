package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.ApiService;
import com.simats.eegfilterpro.api.RetrofitClient;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrationActivity extends AppCompatActivity {

    private EditText nameEditText;
    private EditText emailEditText;
    private EditText passwordEditText;
    private EditText confirmPasswordEditText;
    private CheckBox termsCheckBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        Toolbar toolbar = findViewById(R.id.toolbarReg);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        nameEditText = findViewById(R.id.editTextName);
        emailEditText = findViewById(R.id.editTextInstitutionalEmail);
        passwordEditText = findViewById(R.id.editTextPassword2);
        confirmPasswordEditText = findViewById(R.id.editTextConfirmPassword);
        termsCheckBox = findViewById(R.id.checkBox);

        Button createAccountButton = findViewById(R.id.buttonCreateAccount);
        createAccountButton.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(confirmPassword)) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!termsCheckBox.isChecked()) {
            Toast.makeText(this, "Please agree to the Terms of Service", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService apiService = RetrofitClient.getInstance().getApiService();
        ApiModels.RegisterRequest request = new ApiModels.RegisterRequest(name, email, password);

        apiService.register(request).enqueue(new Callback<ApiModels.RegisterResponse>() {
            @Override
            public void onResponse(Call<ApiModels.RegisterResponse> call, Response<ApiModels.RegisterResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiModels.RegisterResponse authResponse = response.body();
                    if ("success".equals(authResponse.status)) {
                        // Clear old session data
                        getSharedPreferences("ProfilePrefs", MODE_PRIVATE).edit().clear().apply();
                        getSharedPreferences("AuthPrefs", MODE_PRIVATE).edit().clear().apply();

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

                        Toast.makeText(RegistrationActivity.this, "Account created successfully!", Toast.LENGTH_LONG).show();
                        // Navigate to Dashboard (Home Page)
                        Intent intent = new Intent(RegistrationActivity.this, DashboardActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(RegistrationActivity.this, "Registration failed: " + authResponse.message, Toast.LENGTH_SHORT).show();
                    }
                } else {
                    try {
                        String errorBody = response.errorBody().string();
                        Log.e("RegistrationActivity", "Registration failed: " + errorBody);
                        
                        // Extract message if it's a JSON error
                        String displayMessage = "Registration failed. Check your details.";
                        try {
                            // Try to extract the "detail" field from the JSON error response
                            org.json.JSONObject jsonObject = new org.json.JSONObject(errorBody);
                            if (jsonObject.has("detail")) {
                                displayMessage = jsonObject.getString("detail");
                            }
                        } catch (org.json.JSONException e) {
                            Log.e("RegistrationActivity", "Error parsing error JSON", e);
                        }
                        
                        Toast.makeText(RegistrationActivity.this, displayMessage, Toast.LENGTH_LONG).show();
                    } catch (IOException e) {
                        Log.e("RegistrationActivity", "Error reading error body", e);
                        Toast.makeText(RegistrationActivity.this, "Registration failed. Email might be taken.", Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<ApiModels.RegisterResponse> call, Throwable t) {
                Log.e("RegistrationActivity", "Network error", t);
                Toast.makeText(RegistrationActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
