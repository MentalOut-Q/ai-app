package com.example.aiessaycorrector.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.aiessaycorrector.R;
import com.example.aiessaycorrector.model.VocabularyReplacement;
import java.util.List;

public class VocabularyAdapter extends RecyclerView.Adapter<VocabularyAdapter.ViewHolder> {

    private final List<VocabularyReplacement> replacements;

    public VocabularyAdapter(List<VocabularyReplacement> replacements) {
        this.replacements = replacements;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vocabulary, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        VocabularyReplacement replacement = replacements.get(position);
        holder.originalWord.setText(replacement.getOriginalWord());
        holder.replacementWord.setText(replacement.getReplacementWord());
        holder.explanation.setText(replacement.getExplanation());
    }

    @Override
    public int getItemCount() {
        return replacements.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView originalWord;
        TextView replacementWord;
        TextView explanation;
        TextView arrow;

        public ViewHolder(View itemView) {
            super(itemView);
            originalWord = itemView.findViewById(R.id.originalWord);
            replacementWord = itemView.findViewById(R.id.replacementWord);
            explanation = itemView.findViewById(R.id.explanation);
            arrow = itemView.findViewById(R.id.arrow);
        }
    }
}
