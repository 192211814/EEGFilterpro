package com.simats.eegfilterpro;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

public class GuideDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TITLE = "com.simats.eegfilterpro.TITLE";
    public static final String EXTRA_CONTENT = "com.simats.eegfilterpro.CONTENT";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guide_detail);

        String title = getIntent().getStringExtra(EXTRA_TITLE);
        String content = getIntent().getStringExtra(EXTRA_CONTENT);

        Toolbar toolbar = findViewById(R.id.toolbarGuideDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(title != null ? title : "Guide");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        TextView guideContentText = findViewById(R.id.guide_content_text);
        if (content != null) {
            guideContentText.setText(content);
        }

        MaterialButton gotItButton = findViewById(R.id.got_it_button);
        gotItButton.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
