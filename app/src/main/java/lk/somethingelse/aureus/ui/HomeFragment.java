package lk.somethingelse.aureus.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.adapter.CategoryAdapter;
import lk.somethingelse.aureus.adapter.SectionAdapter;
import lk.somethingelse.aureus.databinding.FragmentHomeBinding;
import lk.somethingelse.aureus.model.Category;
import lk.somethingelse.aureus.model.Product;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private FirebaseFirestore db;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        loadCategories();
        loadTopSellSection();
        loadNewArrivalsSection();
    }

    private void loadCategories() {
        db.collection("categories").get().addOnSuccessListener(qds -> {
            if (!qds.isEmpty()) {
                List<Category> categories = qds.toObjects(Category.class);
                CategoryAdapter adapter = new CategoryAdapter(categories, category -> {
                    // Logic to open Category products
                });
                binding.homeCategoriesRecycler.setAdapter(adapter);
            }
        });
    }

    private void loadTopSellSection() {
        db.collection("products")
                .orderBy("rating", Query.Direction.DESCENDING)
                .limit(6)
                .get()
                .addOnSuccessListener(qds -> {
                    if (!qds.isEmpty()) {
                        List<Product> products = qds.toObjects(Product.class);

                        binding.homeTopSell.itemSectionTitle.setText("Top Rated Services");
                        binding.homeTopSell.itemSectionContainer.setLayoutManager(
                                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

                        SectionAdapter adapter = new SectionAdapter(products, this::openProductDetails);
                        binding.homeTopSell.itemSectionContainer.setAdapter(adapter);
                    }
                });
    }

    private void loadNewArrivalsSection() {
        db.collection("products")
                .orderBy("timestamp", Query.Direction.DESCENDING) // Use your date field
                .limit(6)
                .get()
                .addOnSuccessListener(qds -> {
                    if (!qds.isEmpty()) {
                        List<Product> products = qds.toObjects(Product.class);

                        binding.homeNewArrivals.itemSectionTitle.setText("New Treatments");
                        binding.homeNewArrivals.itemSectionContainer.setLayoutManager(
                                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

                        SectionAdapter adapter = new SectionAdapter(products, this::openProductDetails);
                        binding.homeNewArrivals.itemSectionContainer.setAdapter(adapter);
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
//public class HomeFragment extends Fragment {
//    private String pid;
//
//    private FragmentHomeBinding binding;
//
//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//
//    }
//
//    @Override
//    public View onCreateView(LayoutInflater inflater, ViewGroup container,
//                             Bundle savedInstanceState) {
//        binding = FragmentHomeBinding.inflate(inflater, container, false);
//        return binding.getRoot();
//    }
//
//    @Override
//    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
//        super.onViewCreated(view, savedInstanceState);
//
//        loadTopSellProduct();
//    }
//
//    private void loadTopSellProduct(){
//        FirebaseFirestore db = FirebaseFirestore.getInstance();
//        db.collection("products")
//                .whereNotEqualTo("pid", pid)
//                .get()
//                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
//                    @Override
//                    public void onSuccess(QuerySnapshot qds) {
//                        if (!qds.isEmpty()){
//                            List<Product> products = qds.toObjects(Product.class);
//
//                            LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);
//
//                            binding.homeTopSell.itemSectionContainer.setLayoutManager(layoutManager);
//
//
//                            SectionAdapter adapter = new SectionAdapter(products, product -> {
//                                Bundle bundle = new Bundle();
//                                bundle.putString("pid", product.getPid());
//
//                                ProductDetailsFragment fragment = new ProductDetailsFragment();
//                                fragment.setArguments(bundle);
//
//                                getParentFragmentManager().beginTransaction()
//                                        .replace(R.id.container, fragment)
//                                        .addToBackStack(null)
//                                        .commit();
//
//                            });
//                            binding.homeTopSell.itemSectionTitle.setText("Top Selling Products");
//                            binding.homeTopSell.itemSectionContainer.setAdapter(adapter);
//                        }
//                    }
//                });
//    }
//}