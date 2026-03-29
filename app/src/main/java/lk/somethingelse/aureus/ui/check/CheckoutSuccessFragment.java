package lk.somethingelse.aureus.ui.check;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Locale;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.FragmentCheckoutSuccessBinding;
import lk.somethingelse.aureus.ui.CheckoutFragment;
import lk.somethingelse.aureus.ui.HomeFragment;

public class CheckoutSuccessFragment extends Fragment {

    private FragmentCheckoutSuccessBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCheckoutSuccessBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ── Read shared data from parent CheckoutFragment ──
        CheckoutFragment parent = (CheckoutFragment) requireParentFragment();

        binding.successOrderNumber.setText("Order #" + parent.orderNumber);
        binding.successTotalPaid.setText(
                String.format(Locale.US, "LKR %,.2f", parent.orderTotal));
        binding.successPaymentMethod.setText(
                parent.cardLastFour.isEmpty()
                        ? parent.paymentMethod
                        : "•••• " + parent.cardLastFour);
        binding.successDelivery.setText("3-5 business days");

        // Download Receipt
        binding.successDownloadReceipt.setOnClickListener(v ->
                Toast.makeText(getContext(), "Receipt downloaded!", Toast.LENGTH_SHORT).show());

        // Back to Home — pop entire CheckoutFragment off the main back stack
        binding.successBackHome.setOnClickListener(v -> {
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, new HomeFragment())
                    .commit();

            // Clear the checkout from the back stack entirely
            requireActivity().getSupportFragmentManager()
                    .popBackStack(null,
                            androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}