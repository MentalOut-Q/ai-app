package com.example.aiessaycorrector.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aiessaycorrector.EssayDetailActivity;
import com.example.aiessaycorrector.R;
import com.example.aiessaycorrector.model.Essay;

import java.util.List;

public class EssayAdapter extends RecyclerView.Adapter<EssayAdapter.ViewHolder> {
    private List<Essay> essayList;
    private Context context;

    public EssayAdapter(List<Essay> essayList, Context context) {
        this.essayList = essayList;
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_essay_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Essay essay = essayList.get(position);

        holder.textScore.setText("评分: " + essay.getScore() + "分");

        // 截取部分内容显示
        String preview = essay.getContent().length() > 50 ?
                essay.getContent().substring(0, 50) + "..." : essay.getContent();
        holder.textPreview.setText(preview);

        holder.itemView.setOnClickListener(v -> {
            // 跳转到详情页面
            Intent intent = new Intent(context, EssayDetailActivity.class);
            intent.putExtra("essay", essay);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return essayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textScore, textPreview;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textScore = itemView.findViewById(R.id.textScore);
            textPreview = itemView.findViewById(R.id.textPreview);
        }
    }
}