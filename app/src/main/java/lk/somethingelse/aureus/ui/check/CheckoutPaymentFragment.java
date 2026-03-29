package lk.somethingelse.aureus.ui.check;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.FragmentCheckoutPaymentBinding;
import lk.somethingelse.aureus.ui.CheckoutFragment;

public class CheckoutPaymentFragment extends Fragment {

    private FragmentCheckoutPaymentBinding binding;
    private String selectedMethod = "card";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCheckoutPaymentBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.paymentOptionCard.setOnClickListener(v ->
                selectMethod("card"));
        binding.paymentOptionApple.setOnClickListener(v ->
                selectMethod("apple"));
        binding.paymentOptionGoogle.setOnClickListener(v ->
                selectMethod("google"));

        setCardFieldsVisible(true);

        binding.checkoutPaymentBack.setOnClickListener(v ->
                requireParentFragment().getChildFragmentManager().popBackStack());

        binding.checkoutPaymentContinue.setOnClickListener(v -> {
            if (selectedMethod.equals("card")) {
//                String number = binding.paymentCardNumber.getText().toString().trim();
//                String expiry = binding.paymentCardExpiry.getText().toString().trim();
//                String cvv    = binding.paymentCardCvv.getText().toString().trim();

//                if (number.length() < 16 || expiry.isEmpty() || cvv.isEmpty()) {
//                    Toast.makeText(getContext(), "Please complete the card details", Toast.LENGTH_SHORT).show();
//                    return;
//                }
//                String lastFour = number.substring(number.length() - 4);
//                ((CheckoutFragment) requireParentFragment()).onPaymentComplete("Credit Card", lastFour);
            } else {
                String method = selectedMethod.equals("apple") ? "Apple Pay" : "Google Pay";
                ((CheckoutFragment) requireParentFragment()).onPaymentComplete(method, "");
            }
        });
    }

    private void selectMethod(String method) {
        selectedMethod = method;

        binding.paymentOptionCard.setBackground(requireContext().getDrawable(R.drawable.payment_option_default));
        binding.paymentOptionApple.setBackground(requireContext().getDrawable(R.drawable.payment_option_default));
        binding.paymentOptionGoogle.setBackground(requireContext().getDrawable(R.drawable.payment_option_default));

        binding.paymentCardCheck.setVisibility(View.GONE);
        binding.paymentAppleCheck.setVisibility(View.GONE);
        binding.paymentGoogleCheck.setVisibility(View.GONE);

        switch (method) {
            case "card":
                binding.paymentOptionCard.setBackground(requireContext().getDrawable(R.drawable.payment_option_selected));
                binding.paymentCardCheck.setVisibility(View.VISIBLE);
                setCardFieldsVisible(true);
                break;
            case "apple":
                binding.paymentOptionApple.setBackground(requireContext().getDrawable(R.drawable.payment_option_selected));
                binding.paymentAppleCheck.setVisibility(View.VISIBLE);
                setCardFieldsVisible(false);
                break;
            case "google":
                binding.paymentOptionGoogle.setBackground(requireContext().getDrawable(R.drawable.payment_option_selected));
                binding.paymentGoogleCheck.setVisibility(View.VISIBLE);
                setCardFieldsVisible(false);
                break;
        }
    }

    private void setCardFieldsVisible(boolean visible) {
        int v = visible ? View.VISIBLE : View.GONE;
//        binding.paymentCardNumber.setVisibility(v);
//        binding.paymentCardExpiry.setVisibility(v);
//        binding.paymentCardCvv.setVisibility(v);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}