package lk.somethingelse.aureus.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.Firebase;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.ActivitySignUpBinding;
import lk.somethingelse.aureus.model.User;

public class SignUpActivity extends AppCompatActivity {

    private ActivitySignUpBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivitySignUpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        binding.signUpSkip.setOnClickListener(view -> {
            Intent intent = new Intent(SignUpActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });


        findViewById(R.id.sign_up_in).setOnClickListener(V ->{
            Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
            startActivity(intent);
            finish();
        });

        binding.signUp.setOnClickListener(view -> {
            String name = binding.signUpName.getText().toString();
            String email = binding.signUpEmail.getText().toString();
            String password = binding.signUpPassword.getText().toString();
            String confirmPassword = binding.signUpConfirmPassword.getText().toString();
            String mobile = binding.signUpMobile.getText().toString();
//            boolean termsAccepted = binding.aureusTerms.isChecked();

            if (name.isEmpty()){
                binding.signUpName.setError("Name is required");
                binding.signUpName.requestFocus();
                return;
            }
            if (email.isEmpty()){
                binding.signUpEmail.setError("Email is required");
                binding.signUpEmail.requestFocus();
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()){
                binding.signUpEmail.setError("Please Enter a valid email");
                binding.signUpEmail.requestFocus();
                return;
            }
            if (password.isEmpty()){
                binding.signUpPassword.setError("Password is required");
                binding.signUpPassword.requestFocus();
                return;
            }
            if (password.length() <6){
                binding.signUpPassword.setError("Password must be at least 6 characters");
                binding.signUpPassword.requestFocus();
                return;
            }
            if (confirmPassword.isEmpty()){
                binding.signUpConfirmPassword.setError("Please confirm your Password");
                binding.signUpConfirmPassword.requestFocus();
                return;
            }
            if (!password.equals(confirmPassword)){
                binding.signUpConfirmPassword.setError("Password does not match");
                binding.signUpConfirmPassword.requestFocus();
                return;
            }
            if (mobile.isEmpty()){
                binding.signUpMobile.setError("Mobile Number is required");
                binding.signUpMobile.requestFocus();
                return;
            }
            if (!mobile.matches("^0[0-9]{9}$")){
                binding.signUpMobile.setError("Please enter a valid 10-digit mobile number (e.g., 0771234567)");
                binding.signUpMobile.requestFocus();
                return;
            }
//            if (!termsAccepted) {
//                Toast.makeText(RegisterActivity.this, "Please accept the terms and conditions", Toast.LENGTH_SHORT).show();
//                return;
//            }

            mAuth.createUserWithEmailAndPassword(email,password)
                    .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()){

                                String uid = task.getResult().getUser().getUid();
                                User user = User.builder().uid(uid).name(name).email(email).mobile(mobile).build();

                                firestore.collection("users").document(uid).set(user).addOnSuccessListener(new OnSuccessListener<Void>() {
                                    @Override
                                    public void onSuccess(Void unused) {
                                        Toast.makeText(SignUpActivity.this, "User registered successfully", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(SignUpActivity.this , SignInActivity.class);
                                        intent.putExtra("email", email);
                                        intent.putExtra("password", password);
                                        startActivity(intent);
                                        finish();
                                    }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(SignUpActivity.this, "Failed to save details: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                    e.printStackTrace();
                                    }
                            });
                            }
                        }
                    });
        });
    }
}