package lk.somethingelse.aureus.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Locale;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.model.CartItem;
import lk.somethingelse.aureus.model.Product;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final List<CartItem> cartItems;
    private OnQtyListener qtyListener;
    private OnRemoveListener removeListener;

    public CartAdapter(List<CartItem> cartItems) {
        this.cartItems = cartItems;
    }

    public void setQtyListener(OnQtyListener listener) { this.qtyListener = listener; }
    public void setRemoveListener(OnRemoveListener listener) { this.removeListener = listener; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CartItem cartItem = cartItems.get(position);

        holder.cart_qty_add.setOnClickListener(null);
        holder.cart_qty_remove.setOnClickListener(null);
        holder.product_delete.setOnClickListener(null);

        FirebaseFirestore.getInstance()
                .collection("products")
                .whereEqualTo("pid", cartItem.getPid())
                .get()
                .addOnSuccessListener(qds -> {
                    int pos = holder.getAbsoluteAdapterPosition();
                    if (pos == RecyclerView.NO_POSITION) return;

                    if (!qds.isEmpty()) {
                        Product product = qds.getDocuments().get(0).toObject(Product.class);
                        if (product == null) return;

                        // Bind product fields
                        holder.product_name.setText(product.getProd_name());
                        holder.product_price.setText(
                                String.format(Locale.US, "LKR %,.2f", product.getProd_price() * cartItem.getQty()));
                        holder.product_qty.setText(String.valueOf(cartItem.getQty()));

                        if (product.getProd_image() != null && !product.getProd_image().isEmpty()) {
                            Glide.with(holder.itemView.getContext())
                                    .load(product.getProd_image().get(0))
                                    .centerCrop()
                                    .placeholder(R.drawable.uplogo)
                                    .into(holder.product_image);
                        }

                        // Load category name
                        FirebaseFirestore.getInstance()
                                .collection("categories")
                                .whereEqualTo("cat_id", product.getCat_id())
                                .get()
                                .addOnSuccessListener(catQds -> {
                                    if (!catQds.isEmpty()) {
                                        String catName = catQds.getDocuments().get(0).getString("cat_name");
                                        holder.product_category.setText(catName != null ? catName : "");
                                    }
                                });

                        // Add qty
                        holder.cart_qty_add.setOnClickListener(v -> {
                            int p = holder.getAbsoluteAdapterPosition();
                            if (p == RecyclerView.NO_POSITION) return;
                            if (cartItem.getQty() < product.getProd_stock()) {
                                cartItem.setQty(cartItem.getQty() + 1);
                                notifyItemChanged(p);
                                if (qtyListener != null) qtyListener.onChanged(cartItem);
                            }
                        });

                        // Remove qty
                        holder.cart_qty_remove.setOnClickListener(v -> {
                            int p = holder.getAbsoluteAdapterPosition();
                            if (p == RecyclerView.NO_POSITION) return;
                            if (cartItem.getQty() > 1) {
                                cartItem.setQty(cartItem.getQty() - 1);
                                notifyItemChanged(p);
                                if (qtyListener != null) qtyListener.onChanged(cartItem);
                            }
                        });

                        // Delete item
                        holder.product_delete.setOnClickListener(v -> {
                            int p = holder.getAbsoluteAdapterPosition();
                            if (p == RecyclerView.NO_POSITION) return;
                            if (removeListener != null) removeListener.onRemoved(p);
                        });

                    } else {
                        holder.product_name.setText("Product not found");
                        holder.product_price.setText("LKR 0.00");
                        holder.product_qty.setText("0");
                        holder.product_category.setText("");
                    }
                })
                .addOnFailureListener(e -> holder.product_name.setText("Failed to load"));
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView product_image, product_delete;
        TextView product_name, product_category, product_price, product_qty;
        AppCompatButton cart_qty_add, cart_qty_remove;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            product_image    = itemView.findViewById(R.id.item_cart_image);
            product_name     = itemView.findViewById(R.id.item_cart_name);
            product_category = itemView.findViewById(R.id.item_cart_category);
            product_price    = itemView.findViewById(R.id.item_cart_price);
            product_qty      = itemView.findViewById(R.id.item_cart_qty);
            cart_qty_add     = itemView.findViewById(R.id.cart_qty_add);
            cart_qty_remove  = itemView.findViewById(R.id.cart_qty_remove);
            product_delete   = itemView.findViewById(R.id.item_cart_delete);
        }
    }

    public interface OnQtyListener {
        void onChanged(CartItem cartItem);
    }

    public interface OnRemoveListener {
        void onRemoved(int position);
    }
}