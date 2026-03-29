package lk.somethingelse.aureus.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import lk.somethingelse.aureus.R;
import lk.somethingelse.aureus.databinding.FragmentSettingsBinding;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // ── Set initial checkmark based on current mode ──
        int currentMode = AppCompatDelegate.getDefaultNightMode();
        if (currentMode == AppCompatDelegate.MODE_NIGHT_NO) {
            setThemeCheck("light");
        } else if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            setThemeCheck("dark");
        } else {
            setThemeCheck("system");
        }

        // ── Light theme ──
        binding.settingsThemeLight.setOnClickListener(v -> {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            setThemeCheck("light");
        });

        // ── Dark theme ──
        binding.settingsThemeDark.setOnClickListener(v -> {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            setThemeCheck("dark");
        });

        // ── System default ──
        binding.settingsThemeSystem.setOnClickListener(v -> {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            setThemeCheck("system");
        });

        // ── Messages ──
        binding.settingsMessages.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.container, new MessageFragment())
                        .addToBackStack(null)
                        .commit());

        // ── About Aureus ──
        binding.settingsAbout.setOnClickListener(v ->
                Toast.makeText(getContext(), "Aureus Beauty Lounge v1.0", Toast.LENGTH_SHORT).show());

        // ── Privacy Policy ──
        binding.settingsPrivacy.setOnClickListener(v ->
                Toast.makeText(getContext(), "Privacy Policy — coming soon", Toast.LENGTH_SHORT).show());
    }

    private void setThemeCheck(String selected) {
        if (binding == null) return;
        binding.settingsThemeLightCheck.setVisibility(
                selected.equals("light") ? View.VISIBLE : View.GONE);
        binding.settingsThemeDarkCheck.setVisibility(
                selected.equals("dark") ? View.VISIBLE : View.GONE);
        binding.settingsThemeSystemCheck.setVisibility(
                selected.equals("system") ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}