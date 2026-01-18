package com.example.aiessaycorrector;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.aiessaycorrector.adapter.EssayAdapter;
import com.example.aiessaycorrector.model.Essay;
import com.example.aiessaycorrector.network.ApiClient;
import com.example.aiessaycorrector.network.EssayService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EssayAdapter adapter;
    private List<Essay> essayList = new ArrayList<>();
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);

        // 设置RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EssayAdapter(essayList, this);
        recyclerView.setAdapter(adapter);

        // 加载数据
        loadHistoryData();
    }

    private void loadHistoryData() {
        progressBar.setVisibility(View.VISIBLE);

        EssayService apiService = ApiClient.getEssayApiService();
        Call<List<Essay>> call = apiService.getEssayHistory();

        call.enqueue(new Callback<List<Essay>>() {
            @Override
            public void onResponse(Call<List<Essay>> call, Response<List<Essay>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    essayList.clear();
                    essayList.addAll(response.body());
                    adapter.notifyDataSetChanged();

                    if (essayList.isEmpty()) {
                        Toast.makeText(HistoryActivity.this, "暂无历史记录", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(HistoryActivity.this, "获取数据失败", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Essay>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(HistoryActivity.this, "网络连接失败: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

}