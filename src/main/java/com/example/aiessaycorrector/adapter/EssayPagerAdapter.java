package com.example.aiessaycorrector.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import com.example.aiessaycorrector.R;
import java.util.List;

public class EssayPagerAdapter extends PagerAdapter {
    private Context context;
    private List<String> contents;

    public EssayPagerAdapter(Context context, List<String> contents) {
        this.context = context;
        this.contents = contents;
    }

    @Override
    public int getCount() {
        return contents.size();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        // 加载自定义布局
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_essay_content, container, false);

        // 找到TextView并设置内容
        TextView textView = view.findViewById(R.id.tv_content);
        textView.setText(contents.get(position));

        // 添加到容器
        container.addView(view);
        return view;
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    @Override
    public CharSequence getPageTitle(int position) {
        // 设置Tab标题
        return position == 0 ? "原文" : "修改后";
    }
}
