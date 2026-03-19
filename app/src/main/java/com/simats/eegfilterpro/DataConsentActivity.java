package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class DataConsentActivity extends AppCompatActivity {

    private CheckBox confirmAnonymizedCheckbox;
    private CheckBox acknowledgeResearchCheckbox;
    private Button acceptButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_data_consent);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);

        confirmAnonymizedCheckbox = findViewById(R.id.confirm_anonymized_checkbox);
        acknowledgeResearchCheckbox = findViewById(R.id.acknowledge_research_checkbox);
        acceptButton = findViewById(R.id.accept_button);

        CompoundButton.OnCheckedChangeListener checkboxListener = (buttonView, isChecked) -> {
            acceptButton.setEnabled(confirmAnonymizedCheckbox.isChecked() && acknowledgeResearchCheckbox.isChecked());
        };

        confirmAnonymizedCheckbox.setOnCheckedChangeListener(checkboxListener);
        acknowledgeResearchCheckbox.setOnCheckedChangeListener(checkboxListener);

        acceptButton.setOnClickListener(v -> {
            if (acceptButton.isEnabled()) {
                Intent intent = new Intent(DataConsentActivity.this, DashboardActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
