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

public class NewPasswordActivity extends AppCompatActivity {

    private String email;
    private String otp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_password);

        email = getIntent().getStringExtra("email");
        otp = getIntent().getStringExtra("otp");

        Toolbar toolbar = findViewById(R.id.toolbarNewPassword);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        EditText newPasswordEditText = findViewById(R.id.editTextNewPassword);
        EditText confirmPasswordEditText = findViewById(R.id.editTextConfirmNewPassword);

        Button updatePasswordButton = findViewById(R.id.button6);
        updatePasswordButton.setOnClickListener(v -> {
            String newPass = newPasswordEditText.getText().toString();
            String confirmPass = confirmPasswordEditText.getText().toString();

            if (newPass.isEmpty()) {
                Toast.makeText(this, "Enter new password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPass.equals(confirmPass)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPass.length() < 8) {
                Toast.makeText(this, "Password too short", Toast.LENGTH_SHORT).show();
                return;
            }

            updatePasswordButton.setEnabled(false);

            ApiModels.ResetPasswordFinalRequest request = new ApiModels.ResetPasswordFinalRequest(email, otp, newPass);
            RetrofitClient.getInstance().getApiService().resetPasswordFinal(request).enqueue(new Callback<ApiModels.BasicResponse>() {
                @Override
                public void onResponse(Call<ApiModels.BasicResponse> call, Response<ApiModels.BasicResponse> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(NewPasswordActivity.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(NewPasswordActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        updatePasswordButton.setEnabled(true);
                        Toast.makeText(NewPasswordActivity.this, "Error resetting password", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiModels.BasicResponse> call, Throwable t) {
                    updatePasswordButton.setEnabled(true);
                    Toast.makeText(NewPasswordActivity.this, "Network error", Toast.LENGTH_SHORT).show();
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
