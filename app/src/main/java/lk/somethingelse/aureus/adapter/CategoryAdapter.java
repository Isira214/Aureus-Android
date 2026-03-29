package lk.somethingelse.aureus.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.model.Category;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    private List<Category> categories;
    private OnCategoryClickListener listener;
    public CategoryAdapter(List<Category> categories, OnCategoryClickListener listener){
        this.categories = categories;
        this.listener = listener;
    }
    @NonNull
    @Override
    public CategoryAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryAdapter.ViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.cat_textView.setText(category.getCat_name());
        Glide.with(holder.itemView.getContext())
                .load(category.getCat_imageURL())
                .centerCrop()
                .into(holder.cat_imageView);
        holder.itemView.setOnClickListener(v -> {

            Animation animation = AnimationUtils.loadAnimation(v.getContext(), R.anim.click_animation);
            v.startAnimation(animation);

            if (listener != null){
                listener.onCategoryClick(category);
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView cat_imageView;
        TextView cat_textView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cat_imageView = itemView.findViewById(R.id.category_image);
            cat_textView = itemView.findViewById(R.id.category_name);
        }
    }
    public static interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }
}
