package pt.ubi.pdm.boleiasubi;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.fragment.NavHostFragment;

import pt.ubi.pdm.boleiasubi.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private NavController nav;
    private boolean keyboardVisible;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (host == null) {
            throw new IllegalStateException("Missing navigation host");
        }
        nav = host.getNavController();

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            openMainDestination(item.getItemId(), null);
            return true;
        });
        binding.bottomNavigation.setOnItemReselectedListener(item -> {});
        nav.addOnDestinationChangedListener((controller, destination, args) -> {
            if (isMainDestination(destination.getId())) {
                binding.bottomNavigation.getMenu().findItem(destination.getId()).setChecked(true);
            }
            updateChrome();
        });

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            keyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime());
            updateChrome();
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(binding.getRoot());
    }

    private boolean isMainDestination(int id) {
        return id == R.id.exploreFragment || id == R.id.publishFragment || id == R.id.myTripsFragment;
    }

    private void updateChrome() {
        NavDestination destination = nav.getCurrentDestination();
        boolean showBar = destination != null && isMainDestination(destination.getId());
        binding.bottomNavigation.setVisibility(showBar && !keyboardVisible ? View.VISIBLE : View.GONE);
    }

    public void returnToLogin() {
        nav.navigate(R.id.loginFragment, null, new NavOptions.Builder()
                .setPopUpTo(R.id.nav_graph, false)
                .setLaunchSingleTop(true)
                .build());
        updateChrome();
    }

    public void enterExplore() {
        nav.navigate(R.id.exploreFragment, null, new NavOptions.Builder()
                .setPopUpTo(R.id.loginFragment, true)
                .setLaunchSingleTop(true)
                .build());
    }

    public void openMainDestination(int id, Bundle args) {
        NavDestination current = nav.getCurrentDestination();
        if (current == null || current.getId() == id) {
            return;
        }
        if (id == R.id.exploreFragment && nav.popBackStack(id, false)) {
            return;
        }
        nav.navigate(id, args, new NavOptions.Builder()
                .setPopUpTo(R.id.exploreFragment, false)
                .setLaunchSingleTop(true)
                .build());
    }
}
