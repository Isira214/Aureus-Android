package lk.somethingelse.aureus.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.ListFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.List;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.adapter.CategoryAdapter;
import lk.somethingelse.aureus.databinding.FragmentCategoryBinding;
import lk.somethingelse.aureus.model.Category;


public class CategoryFragment extends Fragment {
    private FragmentCategoryBinding binding;
    private CategoryAdapter adapter;

    public CategoryFragment() {
        // Required empty public constructor
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.recyclerViewCat.setLayoutManager(new GridLayoutManager(getContext(),3));

        FirebaseFirestore db = FirebaseFirestore.getInstance();

//        Category c1 = new Category("cat1", "PRP Treatment", "","hjfgsjfg");
//        Category c2 = new Category("cat2", "Chemical Peal", "","gerannyae");
//        Category c3 = new Category("cat3", "GFC treatment", "", "srgjgjfgj");
//        Category c4 = new Category("cat4", "Chin filler", "", "vcbfedrhgnerherhtrhatrhrthj");
//        Category c5 = new Category("cat5", "Microneedling Treatment", "", "hfrghjsretymerymearykemra");
//        Category c6 = new Category("cat6", "Keratin treatment ", "", "ermyeaymearymerayme");
//        Category c7 = new Category("cat7", "Hair cut", "", "mreayearmyearmyery");
//        Category c8 = new Category("cat8", "Hydra Facial.", "", "gfhfghjmtrstumtrmuytr");
//
//        List<Category> cats = List.of(c1,c2,c3,c4,c5,c6,c7,c8);
//
//        WriteBatch batch = db.batch();
//
//        for (Category c : cats){
//            DocumentReference ref = db.collection("categories").document();
//            batch.set(ref, c);
//        }
//        batch.commit();

//        db.collection("categories").add()

        db.collection("categories").get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        QuerySnapshot result = task.getResult();
                        //List<Category> categories = result.toObjects(Category.class);

                        List<Category> categories = task.getResult().toObjects(Category.class);
                        adapter = new CategoryAdapter(categories, category -> {

                            Bundle bundle = new Bundle();
                            bundle.putString("cat_id", category.getCat_id());

                            ProductFragment fragment = new ProductFragment();
                            fragment.setArguments(bundle);

                            getParentFragmentManager().beginTransaction()
                                    .replace(R.id.container, fragment)
                                    .addToBackStack(null)
                                    .commit();

                        });
                        binding.recyclerViewCat.setAdapter(adapter);
                    }
                });
    }
}