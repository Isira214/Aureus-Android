package lk.somethingelse.aureus.ui.check;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.payhere.androidsdk.PHConstants;
import lk.payhere.androidsdk.PHMainActivity;
import lk.payhere.androidsdk.PHResponse;
import lk.payhere.androidsdk.model.InitRequest;
import lk.payhere.androidsdk.model.StatusResponse;
import lk.somethingelse.aureus.databinding.FragmentCheckoutShippingBinding;
import lk.somethingelse.aureus.ui.CheckoutFragment;

public class CheckoutShippingFragment extends Fragment {
    private double currentTotal;
    private FragmentCheckoutShippingBinding binding;
    private boolean shippingActive = false;
    private boolean paymentActive = true;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentCheckoutShippingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getParentFragment() instanceof CheckoutFragment) {
            if (currentTotal > 0) {
                paymentActive = true;
            }
        }

        binding.checkoutSameBilling.setOnCheckedChangeListener((btn, isChecked) ->
                binding.billingAddressSection.setVisibility(isChecked ? View.GONE : View.VISIBLE));

        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        String uid = mAuth.getCurrentUser().getUid();

        binding.checkoutShippingContinue.setOnClickListener(v-> {

            if (paymentActive){
            InitRequest req = new InitRequest();
            req.setSandBox(true);

            req.setMerchantId("1234820");
            req.setMerchantSecret("MzI2MDAwOTkwODIwMTM0NDgwMjI0MjU5MzU1NDc4MTEzMDY4OTkxNA==");
            req.setCurrency("LKR");
            req.setAmount(currentTotal);
            req.setOrderId("Aureus-001");
            req.setItemsDescription("Aureus Store Purchase");

            req.getCustomer().setFirstName(binding.checkoutFullName.getText().toString());
            req.getCustomer().setLastName(binding.checkoutFullName.getText().toString());
            req.getCustomer().setEmail(binding.checkoutEmail.getText().toString());
            req.getCustomer().setPhone(binding.checkoutPhone.getText().toString());
            req.getCustomer().getAddress().setAddress(binding.billingStreet.getText().toString());
            req.getCustomer().getAddress().setCity(binding.billingCity.getText().toString());
            req.getCustomer().getAddress().setCountry("Sri Lanka");

            req.setNotifyUrl("https://aureus.requestcatcher.com/test");

            Intent intent = new Intent(getActivity(), PHMainActivity.class);
            intent.putExtra(PHConstants.INTENT_EXTRA_DATA, req);

            payhereLauncher.launch(intent);
            }
        });

//        binding.checkoutShippingContinue.setOnClickListener(v ->{
//
//            db.collection("users").document(uid).collection("cart")
//                    .get().addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
//                        @Override
//                        public void onSuccess(QuerySnapshot qds) {
//                            if (!qds.isEmpty()){
//                                List<CartItem> cartItems = qds.toObjects(CartItem.class);
//
//                                Order order = new Order();
//                                order.setOrdertId(String.valueOf(System.currentTimeMillis()));
//                                order.setUserId(uid);
//
//                                binding.checkoutShippingContinue.setOnClickListener(v -> {
//                                    String name   = binding.checkoutFullName.getText().toString().trim();
//                                    String street = binding.checkoutStreet.getText().toString().trim();
//                                    String city   = binding.checkoutCity.getText().toString().trim();
//                                    String zip    = binding.checkoutZip.getText().toString().trim();
//                                    String phone  = binding.checkoutPhone.getText().toString().trim();
//
//                                    if (name.isEmpty() || street.isEmpty() || city.isEmpty()
//                                            || zip.isEmpty() || phone.isEmpty()) {
//                                        Toast.makeText(getContext(), "Please fill all shipping fields", Toast.LENGTH_SHORT).show();
//                                        return;
//                                    }
//                                    Order.Address shippingAddress = Order.Address.builder()
//                                            .name(name)
//                                            .street(street)
//                                            .city(city)
//                                            .zipcode(zip)
//                                            .phone(phone).build();
//
//                                    order.setShippingAddress(shippingAddress);
//
//                                    if (!binding.checkoutSameBilling.isChecked()) {
//                                        String bName   = binding.billingFullName.getText().toString().trim();
//                                        String bStreet = binding.billingStreet.getText().toString().trim();
//                                        String bCity   = binding.billingCity.getText().toString().trim();
//                                        String bZip    = binding.billingZip.getText().toString().trim();
//                                        String bPhone  = binding.billingPhone.getText().toString().trim();
//
//                                        if (bName.isEmpty() || bStreet.isEmpty() || bCity.isEmpty()
//                                                || bZip.isEmpty() || bPhone.isEmpty()) {
//                                            Toast.makeText(getContext(), "Please fill all billing fields", Toast.LENGTH_SHORT).show();
//                                            return;
//                                        }
//                                        Order.Address billingAddress = Order.Address.builder()
//                                                .name(bName)
//                                                .street(bStreet)
//                                                .city(bCity)
//                                                .zipcode(bZip)
//                                                .phone(bPhone).build();
//                                        order.setBillingAddress(billingAddress);
//                                    }
//                                    List<Order.OrderItem> orderItems = new ArrayList<>();
//                                    for (CartItem cartItem : cartItems){
//                                        Order.OrderItem orderItem = Order.OrderItem.builder()
//                                                .pId(cartItem.getPid())
//                                                .unit_price(0)
//                                                .quantity(cartItem.getQty()).build();
//                                        orderItems.add(orderItem);
//                                    }
//
//                                    order.setOrderItems(orderItems);
//
//                                    db.collection("orders").document()
//                                            .set(order)
//                                            .addOnSuccessListener(aVoid ->{
//                                                Toast.makeText(getContext(), "Details saved Successfully", Toast.LENGTH_SHORT).show();
//                                                String address = name + "\n" + street + ", " + city + " " + zip;
//
//                                                ((CheckoutFragment) requireParentFragment()).onShippingComplete(address);
//                                            });
//
//
//                                });
//                            }
//
//                        }
//                    });
//        });

    }
    private final ActivityResultLauncher<Intent> payhereLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null){
            Intent data = result.getData();
            if (data.hasExtra(PHConstants.INTENT_EXTRA_RESULT)){
                PHResponse<StatusResponse> response = (PHResponse<StatusResponse>)  data.getSerializableExtra(PHConstants.INTENT_EXTRA_RESULT);

                if (response != null && response.isSuccess()){

                    StatusResponse statusResponse = response.getData();

                    Log.i("PAYHERE","Payment Success!");
                }else {
                    Log.e("PAYHERE", response.getData().getMessage());
                }
            }
        } else if (result.getResultCode() == Activity.RESULT_CANCELED) {
            Log.e("PAYHERE", "Payment Cancelled");
        }
    });

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}