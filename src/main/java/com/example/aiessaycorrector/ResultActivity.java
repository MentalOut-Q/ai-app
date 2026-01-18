package com.example.aiessaycorrector;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.ViewPager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import com.example.aiessaycorrector.adapter.EssayPagerAdapter;
import com.example.aiessaycorrector.adapter.GrammarErrorsAdapter;
import com.example.aiessaycorrector.adapter.SuggestionsAdapter;
import com.example.aiessaycorrector.adapter.VocabularyAdapter;
import com.example.aiessaycorrector.model.ApiResponse;
import com.example.aiessaycorrector.model.CorrectionResult;
import com.example.aiessaycorrector.model.Essay;
import com.example.aiessaycorrector.network.ApiClient;
import com.example.aiessaycorrector.network.EssayService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResultActivity extends AppCompatActivity {

    private Essay essay;
    private CorrectionResult correctionResult;
    private TextView tvScore;
    private ViewPager viewPager;
    private TabLayout tabLayout;
    private RecyclerView rvGrammarErrors, rvSuggestions, rvVocabulary;
    private Button btnSave;
    private MaterialToolbar toolbar;
    private EssayService essayService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // 获取传递的作文和批改结果
        Intent intent = getIntent();
        essay = (Essay) intent.getSerializableExtra("essay");
        correctionResult = (CorrectionResult) intent.getSerializableExtra("correctionResult");

        if (essay == null || correctionResult == null) {
            finish();
            return;
        }

        // 设置作文评分
        essay.setScore(correctionResult.getScore());

        // 初始化视图
        initViews();

        // 初始化API服务
        essayService = ApiClient.getRetrofitInstance().create(EssayService.class);

        // 设置工具栏返回按钮
        toolbar.setNavigationOnClickListener(v -> finish());

        // 显示数据
        displayData();

        // 保存按钮点击事件
        btnSave.setOnClickListener(v -> saveEssay());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvScore = findViewById(R.id.tv_score);
        viewPager = findViewById(R.id.view_pager);
        tabLayout = findViewById(R.id.tab_layout);
        rvGrammarErrors = findViewById(R.id.rv_grammar_errors);
        rvSuggestions = findViewById(R.id.rv_suggestions);
        rvVocabulary = findViewById(R.id.rv_vocabulary);
        btnSave = findViewById(R.id.btn_save);

        // 设置RecyclerView布局管理器
        rvGrammarErrors.setLayoutManager(new LinearLayoutManager(this));
        rvSuggestions.setLayoutManager(new LinearLayoutManager(this));
        rvVocabulary.setLayoutManager(new LinearLayoutManager(this));
    }

    private void displayData() {
        // 显示评分
        tvScore.setText(String.format("评分: %d分", correctionResult.getScore()));

        // 设置ViewPager显示原文和修改后的内容
        List<String> contents = new ArrayList<>();
        contents.add(essay.getContent());
        contents.add(correctionResult.getCorrectedContent() != null ?
                correctionResult.getCorrectedContent() : "无修改内容");

        EssayPagerAdapter pagerAdapter = new EssayPagerAdapter(this, contents);
        viewPager.setAdapter(pagerAdapter);
        tabLayout.setupWithViewPager(viewPager);

        // 设置语法错误列表
        if (correctionResult.getGrammarErrors() != null &&
                !correctionResult.getGrammarErrors().isEmpty()) {
            GrammarErrorsAdapter grammarAdapter = new GrammarErrorsAdapter(correctionResult.getGrammarErrors());
            rvGrammarErrors.setAdapter(grammarAdapter);
        } else {
            findViewById(R.id.tv_grammar_title).setVisibility(View.GONE);
            rvGrammarErrors.setVisibility(View.GONE);
        }

        // 设置写作建议列表
        if (correctionResult.getWritingSuggestions() != null &&
                !correctionResult.getWritingSuggestions().isEmpty()) {
            SuggestionsAdapter suggestionsAdapter = new SuggestionsAdapter(correctionResult.getWritingSuggestions());
            rvSuggestions.setAdapter(suggestionsAdapter);
        } else {
            findViewById(R.id.tv_suggestions_title).setVisibility(View.GONE);
            rvSuggestions.setVisibility(View.GONE);
        }

        // 设置词汇替换建议列表
        if (correctionResult.getVocabularyReplacements() != null &&
                !correctionResult.getVocabularyReplacements().isEmpty()) {
            VocabularyAdapter vocabularyAdapter = new VocabularyAdapter(correctionResult.getVocabularyReplacements());
            rvVocabulary.setAdapter(vocabularyAdapter);
        } else {
            findViewById(R.id.tv_vocabulary_title).setVisibility(View.GONE);
            rvVocabulary.setVisibility(View.GONE);
        }
    }

    private void saveEssay() {
        btnSave.setEnabled(false);
        btnSave.setText("保存中...");

        Call<ApiResponse<Long>> call = essayService.saveEssay(essay);
        call.enqueue(new Callback<ApiResponse<Long>>() {
            @Override
            public void onResponse(Call<ApiResponse<Long>> call, Response<ApiResponse<Long>> response) {
                btnSave.setEnabled(true);
                btnSave.setText("保存作文");

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Long> apiResponse = response.body();
                    if (apiResponse.isSuccess()) {
                        Toast.makeText(ResultActivity.this, "作文保存成功", Toast.LENGTH_SHORT).show();
                        btnSave.setText("已保存");
                        btnSave.setEnabled(false);
                    } else {
                        Toast.makeText(ResultActivity.this,
                                apiResponse.getMessage() != null ? apiResponse.getMessage() : "保存失败",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(ResultActivity.this, "服务器响应错误", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Long>> call, Throwable t) {
                btnSave.setEnabled(true);
                btnSave.setText("保存作文");
                Toast.makeText(ResultActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
