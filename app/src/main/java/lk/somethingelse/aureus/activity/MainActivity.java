package lk.somethingelse.aureus.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.ActivityMainBinding;
import lk.somethingelse.aureus.databinding.SideNavHeaderBinding;
import lk.somethingelse.aureus.model.User;
import lk.somethingelse.aureus.ui.BookFragment;
import lk.somethingelse.aureus.ui.CartFragment;
import lk.somethingelse.aureus.ui.CategoryFragment;
import lk.somethingelse.aureus.ui.FaceFragment;
import lk.somethingelse.aureus.ui.FavFragment;
import lk.somethingelse.aureus.ui.HomeFragment;
import lk.somethingelse.aureus.ui.MessageFragment;
import lk.somethingelse.aureus.ui.ProfileFragment;
import lk.somethingelse.aureus.ui.SettingsFragment;
import lk.somethingelse.aureus.ui.ShopFragment;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener, NavigationBarView.OnItemSelectedListener {
    private ActivityMainBinding binding;
    private SideNavHeaderBinding sideNavHeaderBinding;
    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;
    private ImageView rightSideMenuIcon;
    private ImageView cart;
    private FirebaseAuth mAuth;
    private FirebaseFirestore fireStore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        View headerView = binding.sideNav.getHeaderView(0);
        sideNavHeaderBinding = SideNavHeaderBinding.bind(headerView);

        drawerLayout = binding.drawerLayout;
        toolbar = binding.toolbar;
        navigationView = binding.sideNav;
        bottomNavigationView = binding.bottomNav;
        rightSideMenuIcon = binding.rightSideMenuIcon;
        cart = binding.cart;

        setSupportActionBar(toolbar);

        rightSideMenuIcon.setOnClickListener(v -> {
            if (!drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.openDrawer(GravityCompat.END);
            } else {
                drawerLayout.closeDrawer(GravityCompat.END);
            }
        });
        binding.cart.setOnClickListener(v -> {
            loadFragment(new CartFragment());
            navigationView.getMenu().findItem(R.id.side_nav_cart).setChecked(true);
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END);
            }
        });

        binding.fabScan.setOnClickListener(v -> {
            loadFragment(new FaceFragment());
            navigationView.getMenu().findItem(R.id.side_nav_face).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_scan).setChecked(true);
            if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
                drawerLayout.closeDrawer(GravityCompat.END);
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if(drawerLayout.isDrawerOpen(GravityCompat.END)){
                    drawerLayout.closeDrawer(GravityCompat.END);
                } else {
                    finish();
                }
            }
        });

        navigationView.setNavigationItemSelectedListener(this);
        bottomNavigationView.setOnItemSelectedListener(this);

        if (savedInstanceState == null){
            loadFragment(new HomeFragment());
            navigationView.getMenu().findItem(R.id.side_nav_home).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_home).setChecked(true);
        }
        mAuth = FirebaseAuth.getInstance();
        fireStore = FirebaseFirestore.getInstance();

        //check and load user
        FirebaseUser userIn = mAuth.getCurrentUser();
        if (userIn != null){
            fireStore.collection("users").document(userIn.getUid()).get().addOnSuccessListener(ds -> {
                if (ds.exists()) {
                    User user = ds.toObject(User.class);
                    sideNavHeaderBinding.sideNavUname.setText(user.getName());
                    sideNavHeaderBinding.sideNavEmail.setText(user.getEmail());
                    sideNavHeaderBinding.sideNavPhone.setText(user.getMobile());

                    Glide.with(MainActivity.this)
                            .load(user.getProfilePicUrl())
                            .circleCrop()
                            .into(sideNavHeaderBinding.sideNavProp);
                }else {
                    Log.e("Firestore", "User data not found");
                }
            }).addOnFailureListener(e -> {
                Log.e("Firestore", "Error loading user data"+e.getMessage());
            });
            //hide login button
            navigationView.getMenu().findItem(R.id.side_nav_login).setVisible(false);
            //show side nav items
            navigationView.getMenu().findItem(R.id.side_nav_home).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_shop).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_face).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_book).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_profile).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_message).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_category).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_cart).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_fav).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_order).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_settings).setVisible(true);
            navigationView.getMenu().findItem(R.id.side_nav_logout).setVisible(true);

        }
    }


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int itemId = item.getItemId();

        Menu navMenu = navigationView.getMenu();
        Menu bottomNavMenu = bottomNavigationView.getMenu();

        for (int i = 0; i < navMenu.size(); i++) {
            navMenu.getItem(i).setChecked(false);
        }
        for (int i = 0; i < bottomNavMenu.size(); i++) {
            bottomNavMenu.getItem(i).setChecked(false);
        }

        if (itemId == R.id.side_nav_home || itemId == R.id.bottom_nav_home) {
            loadFragment(new HomeFragment());
            navigationView.getMenu().findItem(R.id.side_nav_home).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_home).setChecked(true);

        }else if (itemId == R.id.side_nav_shop || itemId == R.id.bottom_nav_shops) {
            loadFragment(new ShopFragment());
            navigationView.getMenu().findItem(R.id.side_nav_shop).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_shops).setChecked(true);

        }else if (itemId == R.id.side_nav_face || itemId == R.id.bottom_nav_scan || itemId == R.id.fab_scan) {
            loadFragment(new FaceFragment());
            navigationView.getMenu().findItem(R.id.side_nav_face).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_scan).setChecked(true);

        }else if (itemId == R.id.side_nav_book || itemId == R.id.bottom_nav_book_apoinment) {
            loadFragment(new BookFragment());
            navigationView.getMenu().findItem(R.id.side_nav_book).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_book_apoinment).setChecked(true);

        }else if (itemId == R.id.side_nav_profile || itemId == R.id.bottom_nav_profile) {
            if (mAuth.getCurrentUser() == null){
                Intent intent = new Intent(MainActivity.this, SignInActivity.class);
                startActivity(intent);
                finish();
                return true;
            }
            loadFragment(new ProfileFragment());
            navigationView.getMenu().findItem(R.id.side_nav_profile).setChecked(true);
            bottomNavigationView.getMenu().findItem(R.id.bottom_nav_profile).setChecked(true);

        }else if (itemId == R.id.side_nav_message) {
            loadFragment(new MessageFragment());
            navigationView.getMenu().findItem(R.id.side_nav_message).setChecked(true);

        }else if (itemId == R.id.side_nav_category) {
            loadFragment(new CategoryFragment());
            navigationView.getMenu().findItem(R.id.side_nav_category).setChecked(true);

        }else if (itemId == R.id.side_nav_cart || itemId == R.id.cart) {
            loadFragment(new CartFragment());
            navigationView.getMenu().findItem(R.id.side_nav_cart).setChecked(true);

        }else if (itemId == R.id.side_nav_fav) {
            loadFragment(new FavFragment());
            navigationView.getMenu().findItem(R.id.side_nav_fav).setChecked(true);

        }else if (itemId == R.id.side_nav_order) {
            loadFragment(new FavFragment());
            navigationView.getMenu().findItem(R.id.side_nav_order).setChecked(true);

        }else if (itemId == R.id.side_nav_settings) {
            loadFragment(new SettingsFragment());
            navigationView.getMenu().findItem(R.id.side_nav_settings).setChecked(true);


        }else if (itemId == R.id.side_nav_login) {
            Intent intent = new Intent(MainActivity.this, SignInActivity.class);
            startActivity(intent);
            navigationView.getMenu().findItem(R.id.side_nav_login).setChecked(true);


        }else if (itemId == R.id.side_nav_logout) {
            mAuth.signOut();
            loadFragment(new HomeFragment());
            navigationView.getMenu().clear();
            navigationView.inflateMenu(R.menu.side_nav_menu);

            //View headerView = navigationView.getHeaderView(0);
            navigationView.removeHeaderView(sideNavHeaderBinding.getRoot());
            navigationView.inflateHeaderView(R.layout.side_nav_header);

        }
        if(drawerLayout.isDrawerOpen(GravityCompat.END)){
            drawerLayout.closeDrawer(GravityCompat.END);
        }
        return true;
    }
    private void loadFragment(Fragment fragment){
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.container, fragment);
        transaction.commit();

//        getSupportFragmentManager().beginTransaction().replace(R.id.container, fragment).commit();
    }

    private void clearBottomNavSelection() {
        bottomNavigationView.setItemActiveIndicatorEnabled(false);
        Menu menu = bottomNavigationView.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            menu.getItem(i).setCheckable(false);
        }
    }

    private void restoreBottomNavSelection() {
        bottomNavigationView.setItemActiveIndicatorEnabled(true);
        Menu menu = bottomNavigationView.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            menu.getItem(i).setCheckable(true);
        }
    }

    private void clearSideNavSelection() {
        Menu menu = navigationView.getMenu();
        for (int i = 0; i < menu.size(); i++) {
            menu.getItem(i).setChecked(false);
        }
    }
}