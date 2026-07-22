package com.caisseflow.app.ui.main;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.caisseflow.app.R;
import com.caisseflow.app.databinding.ActivityMainBinding;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController navController;

    private boolean isRoutingReady = false;

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted ->
                    Log.d("MainActivity", "Permission notifications accordée : " + granted));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        splashScreen.setKeepOnScreenCondition(() -> !isRoutingReady);
        splashScreen.setOnExitAnimationListener(splashScreenView -> {
            splashScreenView.getIconView().animate()
                    .setDuration(280)
                    .scaleX(1.1f)
                    .scaleY(1.1f)
                    .alpha(0f)
                    .withEndAction(splashScreenView::remove)
                    .start();
        });

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.navHostFragment);
        if (navHostFragment == null) {
            throw new IllegalStateException("NavHostFragment introuvable dans activity_main.xml");
        }
        navController = navHostFragment.getNavController();
        isRoutingReady = true;

        Set<Integer> topLevelDestinations = new HashSet<>();
        topLevelDestinations.add(R.id.dashboardFragment);
        topLevelDestinations.add(R.id.operationListFragment);
        topLevelDestinations.add(R.id.cashRegisterFragment);
        topLevelDestinations.add(R.id.currencyListFragment);
        topLevelDestinations.add(R.id.settingsFragment);
        AppBarConfiguration appBarConfiguration = new AppBarConfiguration.Builder(topLevelDestinations).build();

        NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);
        NavigationUI.setupWithNavController(binding.bottomNavigationView, navController);

        navController.addOnDestinationChangedListener(this::onDestinationChanged);

        requestNotificationPermissionIfNeeded();
    }

    private void onDestinationChanged(NavController controller, NavDestination destination, Bundle arguments) {
        boolean isChromeVisible = destination.getId() != R.id.splashFragment
                && destination.getId() != R.id.loginFragment
                && destination.getId() != R.id.registerFragment
                && destination.getId() != R.id.biometricLockFragment;
        binding.appBarLayout.setVisibility(isChromeVisible ? android.view.View.VISIBLE : android.view.View.GONE);

        boolean isTopLevel = destination.getId() == R.id.dashboardFragment
                || destination.getId() == R.id.operationListFragment
                || destination.getId() == R.id.cashRegisterFragment
                || destination.getId() == R.id.currencyListFragment
                || destination.getId() == R.id.settingsFragment;
        binding.bottomNavigationView.setVisibility(isChromeVisible && isTopLevel ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
