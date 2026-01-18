package com.example.aiessaycorrector.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.aiessaycorrector.R;
import com.example.aiessaycorrector.model.GrammarError;
import java.util.List;

public class GrammarErrorsAdapter extends RecyclerView.Adapter<GrammarErrorsAdapter.ViewHolder> {

    private final List<GrammarError> grammarErrors;

    public GrammarErrorsAdapter(List<GrammarError> grammarErrors) {
        this.grammarErrors = grammarErrors;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_grammar_error, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GrammarError error = grammarErrors.get(position);
        holder.tvPosition.setText("错误位置: " + error.getPosition());
        holder.tvType.setText("错误类型: " + error.getType());
        holder.tvReason.setText("错误原因: " + error.getReason());
        holder.tvSuggestion.setText("修改建议: " + error.getSuggestion());
    }

    @Override
    public int getItemCount() {
        return grammarErrors.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPosition, tvType, tvReason, tvSuggestion;

        public ViewHolder(View itemView) {
            super(itemView);
            tvPosition = itemView.findViewById(R.id.tv_position);
            tvType = itemView.findViewById(R.id.tv_type);
            tvReason = itemView.findViewById(R.id.tv_reason);
            tvSuggestion = itemView.findViewById(R.id.tv_suggestion);
        }
    }
}
