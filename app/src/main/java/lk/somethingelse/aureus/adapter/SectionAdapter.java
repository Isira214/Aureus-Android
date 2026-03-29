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
import lk.somethingelse.aureus.model.Product;

public class SectionAdapter extends RecyclerView.Adapter<SectionAdapter.ViewHolder> {

    private List<Product> products;
    private OnProductClickListener listener;

    public SectionAdapter(List<Product> product, OnProductClickListener listener){
        this.products = product;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SectionAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product_recycler, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SectionAdapter.ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.product_name.setText(product.getProd_name());
        holder.product_desc.setText(product.getProd_desc());
        holder.product_price.setText("LKR "+product.getProd_price());
//        Glide.with(holder.itemView.getContext())
//                .load(product.getProd_image().get(0))
//                .centerCrop()
//                .placeholder(R.drawable.uplogo)
//                .into(holder.product_image);
        if (product.getProd_image() != null && !product.getProd_image().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(product.getProd_image().get(0))
                    .centerCrop()
                    .placeholder(R.drawable.uplogo)
                    .into(holder.product_image);
        } else {
            // Fallback if there is no image
            Glide.with(holder.itemView.getContext())
                    .load(R.drawable.uplogo)
                    .centerCrop()
                    .into(holder.product_image);
        }

        holder.itemView.setOnClickListener(v -> {
            Animation animation = AnimationUtils.loadAnimation(v.getContext(), R.anim.click_animation);
            v.startAnimation(animation);

            if (listener != null){
                listener.onProductClick(product);
            }
        });
    }

    @Override
    public int getItemCount() {return products.size();}

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView product_image;
        TextView product_name;
        TextView product_price;
        TextView product_desc;


        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            product_image = itemView.findViewById(R.id.item_product_r_image);
            product_name = itemView.findViewById(R.id.item_product_r_name);
            product_price = itemView.findViewById(R.id.item_product_r_price);
            product_desc = itemView.findViewById(R.id.item_product_r_desc);

        }
    }

    // Updated Interface name and method
    public interface OnProductClickListener {
        void onProductClick(Product product);
    }
}