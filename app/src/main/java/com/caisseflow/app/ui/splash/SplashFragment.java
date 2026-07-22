package com.caisseflow.app.ui.splash;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.caisseflow.app.CaisseFlowApp;
import com.caisseflow.app.R;
import com.caisseflow.app.data.repository.AuthRepository;
import com.caisseflow.app.databinding.FragmentSplashBinding;

public class SplashFragment extends Fragment {

    private static final long ROUTING_DELAY_MS = 550L;

    private FragmentSplashBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSplashBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AuthRepository authRepository = ((CaisseFlowApp) requireActivity().getApplication())
                .getAppContainer().authRepository;

        playEntranceAnimation();

        view.postDelayed(() -> {
            if (!isAdded()) {
                return;
            }
            if (!authRepository.isLoggedIn()) {
                navigate(R.id.action_splash_to_login);
            } else if (authRepository.isBiometricEnabled()) {
                navigate(R.id.action_splash_to_biometric);
            } else {
                navigate(R.id.action_splash_to_dashboard);
            }
        }, ROUTING_DELAY_MS);
    }

    private void playEntranceAnimation() {
        binding.splashLogoCard.setAlpha(0f);
        binding.splashLogoCard.setScaleX(0.6f);
        binding.splashLogoCard.setScaleY(0.6f);
        binding.splashTitleText.setAlpha(0f);
        binding.splashSubtitleText.setAlpha(0f);
        binding.splashProgress.setAlpha(0f);

        binding.splashLogoCard.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(400)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        binding.splashTitleText.animate().alpha(1f).setStartDelay(200).setDuration(300).start();
        binding.splashSubtitleText.animate().alpha(1f).setStartDelay(280).setDuration(300).start();
        binding.splashProgress.animate().alpha(1f).setStartDelay(360).setDuration(300).start();
    }

    private void navigate(int actionId) {
        if (isAdded()) {
            NavHostFragment.findNavController(this).navigate(actionId);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
