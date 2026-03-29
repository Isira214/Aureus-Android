package lk.somethingelse.aureus.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.adapter.CartAdapter;
import lk.somethingelse.aureus.databinding.FragmentCartBinding;
import lk.somethingelse.aureus.model.CartItem;
import lk.somethingelse.aureus.model.Product;

public class CartFragment extends Fragment {

    private double ShippingCost = 300;

    private FragmentCartBinding binding;
    private CartAdapter adapter;
    private final List<CartItem> cartItems = new ArrayList<>();
    private double currentTotal = 0.0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCartBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        binding.cartItems.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CartAdapter(cartItems);
        binding.cartItems.setAdapter(adapter);

        adapter.setQtyListener(cartItem -> {
            if (mAuth.getCurrentUser() != null) {
                db.collection("users")
                        .document(mAuth.getCurrentUser().getUid())
                        .collection("cart")
                        .document(cartItem.getDocumentId())
                        .update("qty", cartItem.getQty());
            }
            updateSummary();
        });

        adapter.setRemoveListener(position -> {
            if (mAuth.getCurrentUser() == null) return;
            String docId = cartItems.get(position).getDocumentId();
            db.collection("users")
                    .document(mAuth.getCurrentUser().getUid())
                    .collection("cart")
                    .document(docId)
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        cartItems.remove(position);
                        adapter.notifyItemRemoved(position);
                        adapter.notifyItemRangeChanged(position, cartItems.size());
                        updateItemCount();
                        updateSummary();
                        Toast.makeText(getContext(), "Product has been removed", Toast.LENGTH_SHORT).show();
                    });
        });

        binding.cartProceedBtn.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(getContext(), "Your cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            if (mAuth.getCurrentUser() == null) {
                Toast.makeText(getContext(), "Please sign in to checkout", Toast.LENGTH_SHORT).show();
                return;
            }

            Bundle args = new Bundle();
            args.putDouble("order_total", currentTotal);

            CheckoutFragment checkoutFragment = new CheckoutFragment();
            checkoutFragment.setArguments(args);

            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, checkoutFragment)
                    .addToBackStack(null)
                    .commit();
        });

        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            db.collection("users").document(uid).collection("cart")
                    .get()
                    .addOnSuccessListener(qds -> {
                        cartItems.clear();
                        for (DocumentSnapshot ds : qds.getDocuments()) {
                            CartItem item = ds.toObject(CartItem.class);
                            if (item != null) {
                                item.setDocumentId(ds.getId());
                                cartItems.add(item);
                            }
                        }
                        adapter.notifyDataSetChanged();
                        updateItemCount();
                        updateSummary();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), "Failed to load cart", Toast.LENGTH_SHORT).show());
        }
    }

    private void updateItemCount() {
        int count = cartItems.size();
        binding.cartItemCount.setText(count + (count == 1 ? " item" : " items"));
    }

    private void updateSummary() {
        if (cartItems == null || cartItems.isEmpty()) {
            binding.cartTextSubtotal.setText(String.format(Locale.US, "LKR %,.2f", 0.0));
            binding.cartTextShipping.setText(String.format(Locale.US, "LKR %,.2f", 0.0));
            binding.cartTextTotal.setText(String.format(Locale.US, "LKR %,.2f", 0.0));
            currentTotal = 0.0;
            return;
        }

        List<String> pids = new ArrayList<>();
        for (CartItem item : cartItems) pids.add(item.getPid());

        FirebaseFirestore.getInstance().collection("products")
                .whereIn("pid", pids)
                .get()
                .addOnSuccessListener(qds -> {
                    if (binding == null) return;

                    Map<String, Product> productMap = new HashMap<>();
                    for (DocumentSnapshot ds : qds.getDocuments()) {
                        Product p = ds.toObject(Product.class);
                        if (p != null) productMap.put(p.getPid(), p);
                    }

                    double subtotal = 0;
                    for (CartItem item : cartItems) {
                        Product p = productMap.get(item.getPid());
                        if (p != null) subtotal += p.getProd_price() * item.getQty();
                    }

                    double currentTotal = subtotal + ShippingCost;

                    binding.cartTextSubtotal.setText(String.format(Locale.US, "LKR %,.2f", subtotal));
                    binding.cartTextShipping.setText(String.format(Locale.US, "LKR %,.2f", ShippingCost));
                    binding.cartTextTotal.setText(String.format(Locale.US, "LKR %,.2f", currentTotal));
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}