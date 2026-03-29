package lk.somethingelse.aureus.ui.check;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

import lk.somethingelse.aureus.databinding.FragmentCheckoutReviewBinding;
import lk.somethingelse.aureus.ui.CheckoutFragment;

public class CheckoutReviewFragment extends Fragment {

    private FragmentCheckoutReviewBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCheckoutReviewBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ── Read shared data from parent CheckoutFragment ──
        CheckoutFragment parent = (CheckoutFragment) requireParentFragment();

        binding.reviewShippingAddress.setText(parent.shippingAddress);
        binding.reviewPaymentMethod.setText(
                parent.cardLastFour.isEmpty()
                        ? parent.paymentMethod
                        : parent.paymentMethod + " •••• " + parent.cardLastFour);
        binding.reviewOrderTotal.setText(
                String.format(Locale.US, "LKR %,.2f", parent.orderTotal));

        // Back
        binding.checkoutReviewBack.setOnClickListener(v ->
                requireParentFragment().getChildFragmentManager().popBackStack());

        // Pay Now
        binding.checkoutReviewPayNow.setOnClickListener(v ->
                parent.onOrderConfirmed());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}