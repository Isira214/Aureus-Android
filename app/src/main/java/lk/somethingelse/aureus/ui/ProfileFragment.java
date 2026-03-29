package lk.somethingelse.aureus.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.activity.MainActivity;
import lk.somethingelse.aureus.activity.SignInActivity;
import lk.somethingelse.aureus.databinding.FragmentProfileBinding;
import lk.somethingelse.aureus.model.User;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // ── Load user data from Firestore ──
        if (mAuth.getCurrentUser() != null) {
            String uid = mAuth.getCurrentUser().getUid();
            db.collection("users").document(uid).get()
                    .addOnSuccessListener(ds -> {
                        if (ds.exists() && binding != null) {
                            User user = ds.toObject(User.class);
                            if (user == null) return;

                            // Load profile picture
                            if (user.getProfilePicUrl() != null && !user.getProfilePicUrl().isEmpty()) {
                                Glide.with(this)
                                        .load(user.getProfilePicUrl())
                                        .circleCrop()
                                        .placeholder(R.drawable.uplogo)
                                        .into(binding.profileAvatar);
                            }
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), "Failed to load profile", Toast.LENGTH_SHORT).show());

            // ── Load order count ──
            db.collection("users").document(uid).collection("cart")
                    .get()
                    .addOnSuccessListener(qds -> {
                        if (binding != null)
                            binding.profileOrdersCount.setText(String.valueOf(qds.size()));
                    });
        }

        // ── Navigation: My Orders ──
        binding.profileMyOrders.setOnClickListener(v ->
                navigateTo(new OrderFragment()));

        // ── Navigation: Wishlist ──
        binding.profileWishlist.setOnClickListener(v ->
                navigateTo(new FavFragment()));

        // ── Navigation: Rewards ── (placeholder)
        binding.profileRewards.setOnClickListener(v ->
                Toast.makeText(getContext(), "Rewards coming soon!", Toast.LENGTH_SHORT).show());

        // ── Navigation: Settings ──
        binding.profileSettings.setOnClickListener(v ->
                navigateTo(new SettingsFragment()));

        // ── Sign Out ──
        binding.profileSignOut.setOnClickListener(v -> {
            mAuth.signOut();
            Toast.makeText(getContext(), "Signed out", Toast.LENGTH_SHORT).show();

            // Navigate back to MainActivity and reset state
            Intent intent = new Intent(getActivity(), MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            requireActivity().finish();
        });
    }

    private void navigateTo(Fragment fragment) {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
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