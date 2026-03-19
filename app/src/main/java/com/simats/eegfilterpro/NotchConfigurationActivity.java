package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class NotchConfigurationActivity extends AppCompatActivity {

    private int fileId;
    private EditText freqEdit, qFactorEdit, orderEdit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notch_configuration);

        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbarNotch);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        freqEdit = findViewById(R.id.notch_frequency_edit);
        qFactorEdit = findViewById(R.id.notch_q_factor_edit);
        orderEdit = findViewById(R.id.notch_order_edit);

        findViewById(R.id.apply_notch_button).setOnClickListener(v -> applyFilter());
    }

    private void applyFilter() {
        String freqStr = freqEdit.getText().toString();
        String qStr = qFactorEdit.getText().toString();
        String orderStr = orderEdit.getText().toString();

        if (freqStr.isEmpty() || qStr.isEmpty() || orderStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Navigate to Confirmation screen
        Intent intent = new Intent(this, ConfirmationActivity.class);
        intent.putExtra("file_id", fileId);
        intent.putExtra("filter_type", "notch");
        intent.putExtra("notch_freq", Double.parseDouble(freqStr));
        intent.putExtra("q_factor", Double.parseDouble(qStr));
        intent.putExtra("order", Integer.parseInt(orderStr));
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
