package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.widget.EditText;
import android.widget.Toast;

import com.simats.eegfilterpro.api.ApiModels;
import com.simats.eegfilterpro.api.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reset_password);

        Toolbar toolbar = findViewById(R.id.toolbarReset);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        EditText emailEditText = findViewById(R.id.editTextTextEmailAddress2);
        Button backToLoginButton = findViewById(R.id.button4);
        backToLoginButton.setOnClickListener(v -> {
            finish();
        });

        Button sendOTPButton = findViewById(R.id.button3);
        sendOTPButton.setText("Send OTP");
        sendOTPButton.setOnClickListener(v -> {
            String email = emailEditText.getText().toString().trim();
            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show();
                return;
            }

            // Call API
            ApiModels.ForgotPasswordRequest request = new ApiModels.ForgotPasswordRequest(email);
            RetrofitClient.getInstance().getApiService().forgotPassword(request).enqueue(new Callback<ApiModels.BasicResponse>() {
                @Override
                public void onResponse(Call<ApiModels.BasicResponse> call, Response<ApiModels.BasicResponse> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(ResetPasswordActivity.this, "OTP sent to " + email, Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(ResetPasswordActivity.this, VerificationActivity.class);
                        intent.putExtra("email", email);
                        startActivity(intent);
                    } else {
                        Toast.makeText(ResetPasswordActivity.this, "Error: " + response.message(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiModels.BasicResponse> call, Throwable t) {
                    Toast.makeText(ResetPasswordActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}