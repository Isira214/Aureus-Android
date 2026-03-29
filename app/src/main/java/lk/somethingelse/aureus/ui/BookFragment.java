package lk.somethingelse.aureus.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.RotateAnimation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Locale;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.FragmentBookBinding;
import lk.somethingelse.aureus.model.TreatmentPackage;

public class BookFragment extends Fragment {

    private FragmentBookBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentBookBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.bookRecycler.setLayoutManager(new LinearLayoutManager(getContext()));

        FirebaseFirestore.getInstance()
                .collection("packages")
                .whereEqualTo("status", true)
                .get()
                .addOnSuccessListener(qds -> {
                    if (qds == null || qds.isEmpty()) {
                        Toast.makeText(getContext(), "No packages available", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    List<TreatmentPackage> packages = qds.toObjects(TreatmentPackage.class);
                    binding.bookRecycler.setAdapter(new PackageAdapter(packages));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Failed to load packages", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    // ── Inner Adapter ──────────────────────────────────────────────
    private class PackageAdapter extends RecyclerView.Adapter<PackageAdapter.PackageVH> {

        private final List<TreatmentPackage> packages;

        PackageAdapter(List<TreatmentPackage> packages) {
            this.packages = packages;
        }

        @NonNull
        @Override
        public PackageVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_treatment_package, parent, false);
            return new PackageVH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull PackageVH h, int position) {
            TreatmentPackage pkg = packages.get(position);

            // ── Header data ──
            h.name.setText(pkg.getPkg_name());
            h.duration.setText(pkg.getPkg_duration() + " minutes");
            h.price.setText(String.format(Locale.US, "LKR %,.2f", pkg.getPkg_price()));

            if (pkg.getPkg_imageURL() != null && !pkg.getPkg_imageURL().isEmpty()) {
                Glide.with(h.itemView.getContext())
                        .load(pkg.getPkg_imageURL())
                        .centerCrop()
                        .placeholder(R.drawable.uplogo)
                        .into(h.image);
            }

            // ── Detail data ──
            h.desc.setText(pkg.getPkg_desc());
            h.availability.setText(
                    pkg.getPkg_availability() != null
                            ? pkg.getPkg_availability()
                            : "Available at all Aureus clinics");

            // ── Build includes list ──
            h.includesContainer.removeAllViews();
            if (pkg.getPkg_includes() != null) {
                for (String include : pkg.getPkg_includes()) {
                    View row = LayoutInflater.from(h.itemView.getContext())
                            .inflate(R.layout.item_package_include, h.includesContainer, false);
                    ((TextView) row.findViewById(R.id.include_text)).setText(include);
                    h.includesContainer.addView(row);
                }
            }

            // ── Expand / collapse toggle ──
            h.header.setOnClickListener(v -> {
                boolean isExpanded = h.detail.getVisibility() == View.VISIBLE;

                // Rotate chevron
                float fromDeg = isExpanded ? 0f : 180f;
                float toDeg   = isExpanded ? 180f : 0f;
                RotateAnimation rotate = new RotateAnimation(fromDeg, toDeg,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f);
                rotate.setDuration(200);
                rotate.setFillAfter(true);
                h.chevron.startAnimation(rotate);

                h.detail.setVisibility(isExpanded ? View.GONE : View.VISIBLE);
            });

            // ── Book Appointment ──
            h.bookBtn.setOnClickListener(v ->
                    Toast.makeText(h.itemView.getContext(),
                            "Booking: " + pkg.getPkg_name(), Toast.LENGTH_SHORT).show());
        }

        @Override
        public int getItemCount() {
            return packages.size();
        }

        class PackageVH extends RecyclerView.ViewHolder {
            LinearLayout header, detail, includesContainer;
            ImageView image, chevron;
            TextView name, duration, price, desc, availability;
            MaterialButton bookBtn;

            PackageVH(@NonNull View itemView) {
                super(itemView);
                header             = itemView.findViewById(R.id.package_header);
                detail             = itemView.findViewById(R.id.package_detail);
                image              = itemView.findViewById(R.id.package_image);
                chevron            = itemView.findViewById(R.id.package_chevron);
                name               = itemView.findViewById(R.id.package_name);
                duration           = itemView.findViewById(R.id.package_duration);
                price              = itemView.findViewById(R.id.package_price);
                desc               = itemView.findViewById(R.id.package_desc);
                availability       = itemView.findViewById(R.id.package_availability);
                includesContainer  = itemView.findViewById(R.id.package_includes_container);
                bookBtn            = itemView.findViewById(R.id.package_book_btn);
            }
        }
    }
}