package com.example.aiessaycorrector;

import androidx.appcompat.app.AppCompatActivity;
import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import com.example.aiessaycorrector.model.ApiResponse;
import com.example.aiessaycorrector.model.CorrectionResult;
import com.example.aiessaycorrector.model.Essay;
import com.example.aiessaycorrector.network.ApiClient;
import com.example.aiessaycorrector.network.EssayService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EssayActivity extends AppCompatActivity {

    private EditText etTitle, etContent;
    private Button btnSubmit;
    private ProgressBar progressBar;
    private EssayService essayService;
    private Button btnHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_essay);

        // 初始化视图
        etTitle = findViewById(R.id.et_title);
        etContent = findViewById(R.id.et_content);
        btnSubmit = findViewById(R.id.btn_submit);
        progressBar = findViewById(R.id.progress_bar);

        btnHistory = findViewById(R.id.btn_history);

        // 初始化API服务
        essayService = ApiClient.getRetrofitInstance().create(EssayService.class);

        // 提交按钮点击事件
        btnSubmit.setOnClickListener(v -> submitEssay());

        // 历史记录按钮点击事件
        btnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 跳转到历史记录界面
                Intent intent = new Intent(EssayActivity.this, HistoryActivity.class);
                startActivity(intent);
            }
        });
    }

    private void submitEssay() {
        String title = etTitle.getText().toString().trim();
        String content = etContent.getText().toString().trim();

        // 简单验证
        if (title.isEmpty()) {
            etTitle.setError("请输入作文标题");
            etTitle.requestFocus();
            return;
        }

        if (content.isEmpty()) {
            etContent.setError("请输入作文内容");
            etContent.requestFocus();
            return;
        }

        // 创建作文对象
        Essay essay = new Essay(title, content);

        // 显示加载状态
        showLoading(true);

        // 调用API进行批改
        Call<ApiResponse<CorrectionResult>> call = essayService.correctEssay(essay);

        // 打印请求信息
        okhttp3.Request request = call.request();
        Log.d("Network", "请求 URL: " + request.url());
        Log.d("Network", "请求方法: " + request.method());
        // 若需要打印请求头，可遍历 request.headers()
        for (String name : request.headers().names()) {
            Log.d("Network", "请求头 " + name + ": " + request.header(name));
        }

        call.enqueue(new Callback<ApiResponse<CorrectionResult>>() {
            @Override
            public void onResponse(Call<ApiResponse<CorrectionResult>> call, Response<ApiResponse<CorrectionResult>> response) {
                showLoading(false);
                // 打印响应状态码
                Log.d("Network", "响应码: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<CorrectionResult> apiResponse = response.body();
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        // 批改成功，跳转到结果页面
                        Intent intent = new Intent(EssayActivity.this, ResultActivity.class);
                        intent.putExtra("essay", essay);
                        intent.putExtra("correctionResult", apiResponse.getData());
                        startActivity(intent);
                    } else {
                        Toast.makeText(EssayActivity.this,
                                apiResponse.getMessage() != null ? apiResponse.getMessage() : "批改失败",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(EssayActivity.this, "服务器响应错误", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<CorrectionResult>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(EssayActivity.this, "网络错误: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressBar.setVisibility(View.VISIBLE);
            btnSubmit.setVisibility(View.GONE);
        } else {
            progressBar.setVisibility(View.GONE);
            btnSubmit.setVisibility(View.VISIBLE);
        }
    }
}
