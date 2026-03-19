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

public class VerificationActivity extends AppCompatActivity {

    private android.widget.TextView textViewResendTimer;
    private Button verifyButton;
    private android.os.CountDownTimer countDownTimer;
    private boolean isTimerRunning = false;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);

        email = getIntent().getStringExtra("email");

        Toolbar toolbar = findViewById(R.id.toolbarVerification);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        verifyButton = findViewById(R.id.buttonVerify);
        textViewResendTimer = findViewById(R.id.textViewResendTimer);

        EditText otp1 = findViewById(R.id.otp_1);
        EditText otp2 = findViewById(R.id.otp_2);
        EditText otp3 = findViewById(R.id.otp_3);
        EditText otp4 = findViewById(R.id.otp_4);
        EditText otp5 = findViewById(R.id.otp_5);
        EditText otp6 = findViewById(R.id.otp_6);

        // Start the timer immediately
        startTimer();

        // Handle Resend Click
        textViewResendTimer.setOnClickListener(v -> {
            if (!isTimerRunning) {
                // Call forgot password again
                ApiModels.ForgotPasswordRequest request = new ApiModels.ForgotPasswordRequest(email);
                RetrofitClient.getInstance().getApiService().forgotPassword(request).enqueue(new Callback<ApiModels.BasicResponse>() {
                    @Override
                    public void onResponse(Call<ApiModels.BasicResponse> call, Response<ApiModels.BasicResponse> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(VerificationActivity.this, "OTP Resent!", Toast.LENGTH_SHORT).show();
                            startTimer();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiModels.BasicResponse> call, Throwable t) {
                        Toast.makeText(VerificationActivity.this, "Failed to resend OTP", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });

        verifyButton.setOnClickListener(v -> {
            String otp = otp1.getText().toString() + otp2.getText().toString() + 
                         otp3.getText().toString() + otp4.getText().toString() + 
                         otp5.getText().toString() + otp6.getText().toString();
            
            if (otp.length() < 6) {
                Toast.makeText(this, "Please enter complete OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            verifyButton.setEnabled(false);
            
            ApiModels.VerifyOTPRequest request = new ApiModels.VerifyOTPRequest(email, otp);
            RetrofitClient.getInstance().getApiService().verifyOTP(request).enqueue(new Callback<ApiModels.BasicResponse>() {
                @Override
                public void onResponse(Call<ApiModels.BasicResponse> call, Response<ApiModels.BasicResponse> response) {
                    if (response.isSuccessful()) {
                        if (countDownTimer != null) {
                            countDownTimer.cancel();
                        }
                        Intent intent = new Intent(VerificationActivity.this, NewPasswordActivity.class);
                        intent.putExtra("email", email);
                        intent.putExtra("otp", otp);
                        startActivity(intent);
                        finish();
                    } else {
                        verifyButton.setEnabled(true);
                        Toast.makeText(VerificationActivity.this, "Invalid or expired OTP", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiModels.BasicResponse> call, Throwable t) {
                    verifyButton.setEnabled(true);
                    Toast.makeText(VerificationActivity.this, "Network error", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void startTimer() {
        isTimerRunning = true;
        textViewResendTimer.setEnabled(false);
        textViewResendTimer.setTextColor(getResources().getColor(android.R.color.darker_gray));

        countDownTimer = new android.os.CountDownTimer(45000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                String timeString = String.format("Resend code in 00:%02d", seconds);
                textViewResendTimer.setText(timeString);
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                textViewResendTimer.setText("Resend Code");
                textViewResendTimer.setEnabled(true);
                // Make it look actionable (e.g., blue or primary color)
                // Using default text color or specific color if defined
                textViewResendTimer.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}