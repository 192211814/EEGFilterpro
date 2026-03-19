package com.simats.eegfilterpro;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.simats.eegfilterpro.FirParametersActivity;
import com.simats.eegfilterpro.IirParametersActivity;

public class SelectFilterImplementationActivity extends AppCompatActivity {

    private String filterType;
    private int fileId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_filter_implementation);

        filterType = getIntent().getStringExtra("filter_type");
        fileId = getIntent().getIntExtra("file_id", -1);

        Toolbar toolbar = findViewById(R.id.toolbarSelectImp);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        findViewById(R.id.fir_filter_card).setOnClickListener(v -> navigateToParameters("FIR"));
        findViewById(R.id.iir_filter_card).setOnClickListener(v -> navigateToParameters("IIR"));
    }

    private void navigateToParameters(String implementation) {
        Intent intent;
        if ("FIR".equals(implementation)) {
            intent = new Intent(this, FirParametersActivity.class);
        } else {
            intent = new Intent(this, IirParametersActivity.class);
        }
        
        if (getIntent().getExtras() != null) {
            intent.putExtras(getIntent().getExtras());
        }
        
        intent.putExtra("implementation", implementation);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
