package lk.somethingelse.aureus.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.adapter.CategoryAdapter;
import lk.somethingelse.aureus.adapter.ProductAdapter;
import lk.somethingelse.aureus.adapter.SectionAdapter;
import lk.somethingelse.aureus.databinding.FragmentShopBinding;
import lk.somethingelse.aureus.model.Category;
import lk.somethingelse.aureus.model.Product;

public class ShopFragment extends Fragment {

    private FragmentShopBinding binding;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentShopBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        loadTopSelling();
        loadCategories();
        loadOtherProducts();
    }

    private void loadTopSelling() {
        db.collection("products")
                .whereEqualTo("status", true)
                .limit(5)
                .get()
                .addOnSuccessListener(qds -> {
                    if (!qds.isEmpty()) {
                        List<Product> products = qds.toObjects(Product.class);

                        binding.shopTopSell.itemSectionTitle.setText("Top Selling Products");
                        binding.shopTopSell.itemSectionContainer.setLayoutManager(
                                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

                        SectionAdapter adapter = new SectionAdapter(products, this::openProductDetails);
                        binding.shopTopSell.itemSectionContainer.setAdapter(adapter);
                    }
                });
    }

    private void loadCategories() {
        db.collection("categories")
                .get()
                .addOnSuccessListener(qds -> {
                    if (!qds.isEmpty()) {
                        List<Category> categories = qds.toObjects(Category.class);

                        binding.categoriesRecycler.setLayoutManager(
                                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

                        CategoryAdapter adapter = new CategoryAdapter(categories, category -> {
                        });
                        binding.categoriesRecycler.setAdapter(adapter);
                    }
                });
    }

    private void loadOtherProducts() {
        db.collection("products")
                .get()
                .addOnSuccessListener(qds -> {
                    if (!qds.isEmpty()) {
                        List<Product> products = qds.toObjects(Product.class);

                        // Using Grid with 2 columns for "Other Products"
                        binding.productsRecycler.setLayoutManager(new GridLayoutManager(getContext(), 2));
                        binding.productsRecycler.setNestedScrollingEnabled(false);

                        ProductAdapter adapter = new ProductAdapter(products, this::openProductDetails);
                        binding.productsRecycler.setAdapter(adapter);
                    }
                });
    }

    private void openProductDetails(Product product) {
        Bundle bundle = new Bundle();
        bundle.putString("pid", product.getPid());

        ProductDetailsFragment fragment = new ProductDetailsFragment();
        fragment.setArguments(bundle);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.container, fragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}