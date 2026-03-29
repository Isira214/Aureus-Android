package lk.somethingelse.aureus.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.FragmentCheckoutBinding;
import lk.somethingelse.aureus.ui.check.CheckoutPaymentFragment;
import lk.somethingelse.aureus.ui.check.CheckoutReviewFragment;
import lk.somethingelse.aureus.ui.check.CheckoutShippingFragment;
import lk.somethingelse.aureus.ui.check.CheckoutSuccessFragment;

public class CheckoutFragment extends Fragment {

    private FragmentCheckoutBinding binding;
    public String shippingAddress = "";
    public String paymentMethod   = "";
    public double orderTotal       = 0.0;
    public String orderNumber      = "";
    public String cardLastFour     = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getArguments() != null) {
            orderTotal = getArguments().getDouble("order_total", 0.0);
        }

        orderNumber = "AUR-" + (10000 + (int)(Math.random() * 90000));
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCheckoutBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        getActivity().findViewById(R.id.bottom_nav).setVisibility(View.GONE);
        getActivity().findViewById(R.id.fab_scan).setVisibility(View.GONE);
        getActivity().findViewById(R.id.fab_message).setVisibility(View.GONE);

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = mAuth.getCurrentUser().getUid();

        binding.checkoutContainer.setOnClickListener(v ->{
            db.collection("users").document(uid).collection("cart")
                    .get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                        @Override
                        public void onSuccess(QuerySnapshot queryDocumentSnapshots) {

        getActivity().getOnBackPressedDispatcher().addCallback(
                getViewLifecycleOwner(), new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (getChildFragmentManager().getBackStackEntryCount() > 0) {
                            getChildFragmentManager().popBackStack();
                        } else {
                            requireActivity().getSupportFragmentManager().popBackStack();
                        }
                    }
                });

        if (savedInstanceState == null) {
            loadStep(new CheckoutShippingFragment(), false);
        }
                        }
                    });
                });

    }

    public void loadStep(Fragment fragment, boolean addToBackStack) {
        FragmentTransaction tx = getChildFragmentManager().beginTransaction();
        tx.replace(R.id.checkout_container, fragment);
        if (addToBackStack) tx.addToBackStack(null);
        tx.commit();
    }

    public void onShippingComplete(String address) {
        this.shippingAddress = address;
        loadStep(new CheckoutPaymentFragment(), true);
    }

    public void onPaymentComplete(String method, String lastFour) {
        this.paymentMethod = method;
        this.cardLastFour  = lastFour;
        loadStep(new CheckoutReviewFragment(), true);
    }

    public void onOrderConfirmed() {
        getChildFragmentManager().popBackStack(null,
                androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        loadStep(new CheckoutSuccessFragment(), false);
    }

    @Override
    public void onResume() {
        super.onResume();
        getActivity().findViewById(R.id.bottom_nav).setVisibility(View.GONE);
        getActivity().findViewById(R.id.fab_scan).setVisibility(View.GONE);
        getActivity().findViewById(R.id.fab_message).setVisibility(View.GONE);
    }

    @Override
    public void onStop() {
        super.onStop();
        getActivity().findViewById(R.id.bottom_nav).setVisibility(View.VISIBLE);
        getActivity().findViewById(R.id.fab_scan).setVisibility(View.VISIBLE);
        getActivity().findViewById(R.id.fab_message).setVisibility(View.VISIBLE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}