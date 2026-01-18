package com.example.aiessaycorrector;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aiessaycorrector.model.Essay;

public class EssayDetailActivity extends AppCompatActivity {
    private TextView textOriginal, textCorrected, textScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_essay_detail);

        textOriginal = findViewById(R.id.textOriginal);
        textCorrected = findViewById(R.id.textCorrected);
        textScore = findViewById(R.id.textScore);

        Essay essay = (Essay) getIntent().getSerializableExtra("essay");
        if (essay != null) {
            displayEssayDetails(essay);
        }
    }

    private void displayEssayDetails(Essay essay) {
        textOriginal.setText("原文:\n" + essay.getContent());
        textCorrected.setText("修改后:\n" + essay.getCorrectedContent());
        textScore.setText("评分: " + essay.getScore() + "分");
    }
}
