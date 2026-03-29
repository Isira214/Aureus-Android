package lk.somethingelse.aureus.ui;

import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;

import java.util.Arrays;
import java.util.List;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.adapter.ProductAdapter;
import lk.somethingelse.aureus.databinding.FragmentProductBinding;
import lk.somethingelse.aureus.model.Product;

public class ProductFragment extends Fragment {

    private FragmentProductBinding binding;
    private ProductAdapter adapter;
    private String cat_id;

    public ProductFragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            cat_id = getArguments().getString("cat_id");
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentProductBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerViewProd.setLayoutManager(new GridLayoutManager(getContext(), 2));
        FirebaseFirestore db = FirebaseFirestore.getInstance();

//        Product p1 = new Product("pid1", "cat1", "night cream", "gsdhehgfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,12, true);
//        Product p2 = new Product("pid2", "cat1", "cream", "sdgsd", Arrays.asList("imageURL1", "imageURL2"), 2000,11, false);
//        Product p3 = new Product("pid3", "cat1", "white cream", "gsdhegasdgadgadhgfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,10, true);
//        Product p4 = new Product("pid4", "cat1", "prp", "gsdheadsghgfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,13, true);
//        Product p5 = new Product("pid5", "cat1", "color cream", "gsdhehgdsagafedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,14, true);
//        Product p6 = new Product("pid6", "cat6", "gel cream", "gsdhehgfsdgaedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,15, true);
//        Product p7 = new Product("pid4", "cat1", "face cream", "gsdhehgfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,16, true);
//        Product p8 = new Product("pid7", "cat6", "gel", "gsdhehagdsgasdggfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,1, true);
//        Product p9 = new Product("pid8", "cat7", "hair grown oil", "gsdhehdsagfgxhfdhfghjfghjfxgjadsggfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,18, true);
//        Product p10 = new Product("pid9", "cat7", "oil", "gsdhehdsgafgjfxgjfxgjfgjtgfrjftrgjfxghjfgxjfgsdgaggfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,17, true);
//        Product p11 = new Product("pid7", "cat5", "nail polish", "gsdhehgasfgxjfgxjfgjfgxjfgjftgj87987dggfedrv", Arrays.asList("imageURL1", "imageURL2"), 2000,19, true);
//
//        List<Product> list = List.of(p1,p2,p3,p4,p5,p6,p7,p8,p9,p10,p11);
//        WriteBatch batch = db.batch();
//        for (Product p : list){
//            batch.set(db.collection("products").document(), p);
//        }
//        batch.commit();


        db.collection("products")
                .whereEqualTo("cat_id", cat_id)
                .orderBy("prod_name", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(ds -> {
                    if (!ds.isEmpty()) {
                        List<Product> products = ds.toObjects(Product.class);
                        adapter = new ProductAdapter(products, product -> {

                            Bundle bundle = new Bundle();
                            bundle.putString("pid", product.getPid());

                            ProductDetailsFragment fragment = new ProductDetailsFragment();
                            fragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.container, fragment)
                                    .addToBackStack(null)
                                    .commit();

                        });
                        binding.recyclerViewProd.setAdapter(adapter);
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.e("Firestore", "Error:"+e.getMessage());
                    }
    });
        getActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(), new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                requireActivity().getSupportFragmentManager().popBackStack();
            }
        });
    }
}