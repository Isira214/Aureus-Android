package lk.somethingelse.aureus.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.List;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.activity.SignInActivity;
import lk.somethingelse.aureus.adapter.SectionAdapter;
import lk.somethingelse.aureus.adapter.SliderAdapter;
import lk.somethingelse.aureus.databinding.FragmentProductDetailsBinding;
import lk.somethingelse.aureus.model.CartItem;
import lk.somethingelse.aureus.model.Product;

public class ProductDetailsFragment extends Fragment {
    private FragmentProductDetailsBinding binding;
    private String cat_id;
    private String pid;
    private int product_qty = 1;
    private int avb_qty = 10;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            pid = getArguments().getString("pid");
            cat_id = getArguments().getString("cat_id");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProductDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        getActivity().findViewById(R.id.bottom_nav).setVisibility(View.GONE);
        getActivity().findViewById(R.id.fab_scan).setVisibility(View.GONE);


        getActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                requireActivity().getSupportFragmentManager().popBackStack();
            }
        });

        //Load from Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("products")
                .whereEqualTo("pid", pid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot qds) {
                        if (!qds.isEmpty()) {
                            Product product = qds.getDocuments().get(0).toObject(Product.class);

                            SliderAdapter adapter = new SliderAdapter(product.getProd_image());
                            binding.productSliderImage.setAdapter(adapter);

                            binding.dotsIndicator.attachTo(binding.productSliderImage);

                            FirebaseFirestore.getInstance().collection("categories")
                                    .whereEqualTo("cat_id", product.getCat_id())
                                    .get()
                                    .addOnSuccessListener(querySnapshot -> {
                                        if (!querySnapshot.isEmpty()) {
                                            String categoryName = querySnapshot.getDocuments().get(0).getString("cat_name");
                                            binding.categoryName.setText(categoryName);
                                        }
                                    });

                            binding.productName.setText(product.getProd_name());

                            binding.productDesc.setText(product.getProd_desc());

                            binding.productRating.setRating(product.getRating());
                            binding.productPrice.setText("LKR " + product.getProd_price()+ "0");

                            avb_qty = product.getProd_stock();
                            binding.avbQty.setText(String.valueOf(avb_qty));

                            if (avb_qty == 0) {
                                product_qty = 0;
                                binding.productQty.setText("0");

                                binding.productAddToCart.setEnabled(false);
                                binding.productBuyNow.setEnabled(false);

                                binding.productAddToCart.setText("Out of Stock");
                            } else {

                                product_qty = 1;
                                binding.productQty.setText("1");

                                binding.productAddToCart.setEnabled(true);
                                binding.productBuyNow.setEnabled(true);
                                binding.productAddToCart.setText("Add to Cart");
                            }
                        }
                    }
                });

        binding.qtyRemove.setOnClickListener(V -> {
            if (product_qty > 1){
                product_qty--;
                binding.productQty.setText(String.valueOf(product_qty));
            }
        });
        binding.qtyAdd.setOnClickListener(V -> {
            if (product_qty < avb_qty){
                product_qty++;
                binding.productQty.setText(String.valueOf(product_qty));
            }
        });


        loadTopSellProduct();

        binding.productAddToCart.setOnClickListener(V -> {
            FirebaseAuth mAuth = FirebaseAuth.getInstance();
            if (mAuth.getCurrentUser() == null){
                Intent intent = new Intent(getActivity(), SignInActivity.class);
                startActivity(intent);
            }else {
                CartItem cartItem = new CartItem(pid, product_qty);
                String uid = mAuth.getCurrentUser().getUid();
                db.collection("users").document(uid).collection("cart")
                        .document(pid)
                        .set(cartItem)
                        .addOnSuccessListener(new OnSuccessListener<Void>() {
                            @Override
                            public void onSuccess(Void unused) {
                                Toast.makeText(getContext(), "Item added to the cart!", Toast.LENGTH_SHORT).show();

                            }
                        });
            }
            //Add to cart
        });
        binding.productBuyNow.setOnClickListener(V -> {
            //Buy now
        });
    }
    private void loadTopSellProduct(){

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("products")
                .whereNotEqualTo("pid", pid)
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot qds) {
                        if (!qds.isEmpty()){
                            List<Product> products = qds.toObjects(Product.class);

                            LinearLayoutManager layoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false);

                            binding.pdTopSell.itemSectionContainer.setLayoutManager(layoutManager);

                            SectionAdapter adapter = new SectionAdapter(products, product -> {
                                Bundle bundle = new Bundle();
                                bundle.putString("pid", product.getPid());

                                ProductDetailsFragment fragment = new ProductDetailsFragment();
                                fragment.setArguments(bundle);

                                getParentFragmentManager().beginTransaction()
                                        .replace(R.id.container, fragment)
                                        .addToBackStack(null)
                                        .commit();

                            });
                            binding.pdTopSell.itemSectionTitle.setText("Top Selling Products");
                            binding.pdTopSell.itemSectionContainer.setAdapter(adapter);
                        }
                    }
                });
    }

    @Override
    public void onStop() {
        super.onStop();
        getActivity().findViewById(R.id.bottom_nav).setVisibility(View.VISIBLE);
        getActivity().findViewById(R.id.fab_scan).setVisibility(View.VISIBLE);
    }

    @Override
    public void onResume() {
        super.onResume();
        getActivity().findViewById(R.id.bottom_nav).setVisibility(View.GONE);
        getActivity().findViewById(R.id.fab_scan).setVisibility(View.GONE);
    }
}